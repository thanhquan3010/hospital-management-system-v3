package com.hospital.service;

import com.hospital.dto.PharmacyDashboardDTO;
import com.hospital.dto.PharmacyDispenseDTO;
import com.hospital.dto.PharmacyDispenseStatusUpdateRequest;
import com.hospital.entity.Prescription;
import com.hospital.entity.PrescriptionItem;
import com.hospital.entity.RxDispense;
import com.hospital.entity.RxDispenseAllocation;
import com.hospital.entity.RxDispenseItem;
import com.hospital.entity.User;
import com.hospital.enums.NotificationType;
import com.hospital.enums.Role;
import com.hospital.enums.RxDispenseStatus;
import com.hospital.event.PrescriptionCreatedEvent;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.repository.RxDispenseRepository;
import com.hospital.repository.RxInventoryBatchRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PharmacyDispenseService {

    private final RxDispenseRepository rxDispenseRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;
    private final PharmacyInventoryService pharmacyInventoryService;
    private final RxInventoryBatchRepository rxInventoryBatchRepository;

    @Transactional(readOnly = true)
    public PharmacyDashboardDTO getDashboardStats() {
        LocalDate today = LocalDate.now();
        return PharmacyDashboardDTO.builder()
                .totalDispenses(rxDispenseRepository.count())
                .pendingVerification(rxDispenseRepository.countByStatus(RxDispenseStatus.PENDING_VERIFICATION))
                .verified(rxDispenseRepository.countByStatus(RxDispenseStatus.VERIFIED))
                .readyForPickup(rxDispenseRepository.countByStatus(RxDispenseStatus.READY_FOR_PICKUP))
                .dispensed(rxDispenseRepository.countByStatus(RxDispenseStatus.DISPENSED))
                .cancelled(rxDispenseRepository.countByStatus(RxDispenseStatus.CANCELLED))
                .totalInventoryBatches(rxInventoryBatchRepository.count())
                .totalUnitsOnHand(rxInventoryBatchRepository.sumQuantityOnHand())
                .lowStockBatches(rxInventoryBatchRepository.countLowStockBatches())
                .nearExpiryBatches(rxInventoryBatchRepository.countNearExpiryBatches(today, today.plusDays(30)))
                .expiredBatches(rxInventoryBatchRepository.countExpiredBatches(today))
                .build();
    }

    @Transactional(readOnly = true)
    public List<PharmacyDispenseDTO> getDispenses(RxDispenseStatus status) {
        List<RxDispense> dispenses = status == null
                ? rxDispenseRepository.findAllByOrderByCreatedAtDesc()
                : rxDispenseRepository.findByStatusOrderByCreatedAtAsc(status);

        return dispenses.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PharmacyDispenseDTO getDispenseById(Long id) {
        return toDTO(findDispense(id));
    }

    @Transactional
    public PharmacyDispenseDTO updateStatus(Long dispenseId,
                                            Long actorUserId,
                                            String actorEmail,
                                            PharmacyDispenseStatusUpdateRequest request) {
        RxDispense dispense = findDispense(dispenseId);
        RxDispenseStatus nextStatus = request.getStatus();
        RxDispenseStatus currentStatus = dispense.getStatus();

        validateTransition(currentStatus, nextStatus);

        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (nextStatus == RxDispenseStatus.READY_FOR_PICKUP) {
            pharmacyInventoryService.allocateForDispense(dispense, actor, actorEmail, request.getNotes());
        }

        if (nextStatus == RxDispenseStatus.CANCELLED && currentStatus == RxDispenseStatus.READY_FOR_PICKUP) {
            pharmacyInventoryService.releaseAllocationForCancelledDispense(dispense, actor, actorEmail, request.getNotes());
        }

        dispense.setProcessedBy(actor);
        dispense.setStatus(nextStatus);
        dispense.setFulfillmentNotes(trimToNull(request.getNotes()));

        LocalDateTime now = LocalDateTime.now();
        switch (nextStatus) {
            case VERIFIED -> dispense.setVerifiedAt(now);
            case READY_FOR_PICKUP -> dispense.setReadyAt(now);
            case DISPENSED -> dispense.setDispensedAt(now);
            case CANCELLED -> dispense.setCancelledAt(now);
            default -> {
            }
        }

        RxDispense saved = rxDispenseRepository.save(dispense);

        auditLogService.logAction(
                "UPDATE_STATUS",
                "RxDispense",
                saved.getId(),
                "User " + actorEmail + " changed pharmacy status to " + nextStatus
                        + " for prescription " + saved.getPrescription().getId());

        notifyPatient(saved);
        return toDTO(saved);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handlePrescriptionCreated(PrescriptionCreatedEvent event) {
        if (rxDispenseRepository.existsByPrescriptionId(event.getPrescriptionId())) {
            return;
        }

        Prescription prescription = prescriptionRepository.findById(event.getPrescriptionId())
                .orElseThrow(() -> new NotFoundException("Prescription not found"));

        RxDispense dispense = RxDispense.builder()
                .prescription(prescription)
                .status(RxDispenseStatus.PENDING_VERIFICATION)
                .items(prescription.getItems().stream()
                        .map(this::buildDispenseItem)
                        .collect(Collectors.toList()))
                .build();

        dispense.getItems().forEach(item -> item.setDispense(dispense));

        RxDispense saved = rxDispenseRepository.save(dispense);

        auditLogService.logAction(
                "CREATE",
                "RxDispense",
                saved.getId(),
                "Prescription " + prescription.getId() + " was queued for pharmacy fulfillment");

        notifyOperationalStaff(saved);
    }

    private RxDispense findDispense(Long id) {
        return rxDispenseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pharmacy dispense record not found"));
    }

    private RxDispenseItem buildDispenseItem(PrescriptionItem item) {
        return RxDispenseItem.builder()
                .prescriptionItem(item)
                .medicationName(item.getMedicationName())
                .dosage(item.getDosage())
                .frequency(item.getFrequency())
                .durationDays(item.getDurationDays())
                .instructions(item.getInstructions())
                .quantityRequired(calculateRequiredQuantity(item))
                .build();
    }

    private void validateTransition(RxDispenseStatus currentStatus, RxDispenseStatus nextStatus) {
        if (currentStatus == nextStatus) {
            throw new BadRequestException("Dispense is already in status " + nextStatus);
        }

        boolean allowed = switch (currentStatus) {
            case PENDING_VERIFICATION -> nextStatus == RxDispenseStatus.VERIFIED || nextStatus == RxDispenseStatus.CANCELLED;
            case VERIFIED -> nextStatus == RxDispenseStatus.READY_FOR_PICKUP || nextStatus == RxDispenseStatus.CANCELLED;
            case READY_FOR_PICKUP -> nextStatus == RxDispenseStatus.DISPENSED || nextStatus == RxDispenseStatus.CANCELLED;
            case DISPENSED, CANCELLED -> false;
        };

        if (!allowed) {
            throw new BadRequestException(
                    "Cannot change pharmacy status from " + currentStatus + " to " + nextStatus);
        }
    }

    private void notifyOperationalStaff(RxDispense dispense) {
        List<User> recipients = userRepository.findByRoleIn(Arrays.asList(Role.ADMIN, Role.STAFF));
        String message = "Prescription " + dispense.getPrescription().getAppointment().getBookingCode()
                + " for " + dispense.getPrescription().getPatientProfile().getFullName()
                + " is waiting for pharmacy verification.";

        for (User recipient : recipients) {
            notificationService.createNotification(
                    recipient.getId(),
                    NotificationType.SYSTEM_ALERT,
                    "Prescription queued for pharmacy",
                    message,
                    dispense.getId(),
                    "RX_DISPENSE");
        }
    }

    private void notifyPatient(RxDispense dispense) {
        Long patientUserId = dispense.getPrescription().getPatientProfile().getUser().getId();

        switch (dispense.getStatus()) {
            case READY_FOR_PICKUP -> notificationService.createNotification(
                    patientUserId,
                    NotificationType.PRESCRIPTION_READY,
                    "Prescription ready for pickup",
                    "Your prescription " + dispense.getPrescription().getAppointment().getBookingCode()
                            + " is ready for pickup.",
                    dispense.getPrescription().getId(),
                    "PRESCRIPTION");
            case DISPENSED -> notificationService.createNotification(
                    patientUserId,
                    NotificationType.SYSTEM_ALERT,
                    "Prescription dispensed",
                    "Your prescription has been marked as dispensed.",
                    dispense.getPrescription().getId(),
                    "PRESCRIPTION");
            case CANCELLED -> notificationService.createNotification(
                    patientUserId,
                    NotificationType.SYSTEM_ALERT,
                    "Prescription fulfilment cancelled",
                    "Please contact the hospital regarding your prescription fulfilment.",
                    dispense.getPrescription().getId(),
                    "PRESCRIPTION");
            default -> {
            }
        }
    }

    private PharmacyDispenseDTO toDTO(RxDispense dispense) {
        return PharmacyDispenseDTO.builder()
                .id(dispense.getId())
                .prescriptionId(dispense.getPrescription().getId())
                .appointmentId(dispense.getPrescription().getAppointment().getId())
                .bookingCode(dispense.getPrescription().getAppointment().getBookingCode())
                .patientName(dispense.getPrescription().getPatientProfile().getFullName())
                .doctorName(dispense.getPrescription().getDoctor().getFullName())
                .diagnosis(dispense.getPrescription().getDiagnosis())
                .status(dispense.getStatus())
                .fulfillmentNotes(dispense.getFulfillmentNotes())
                .processedByEmail(dispense.getProcessedBy() != null ? dispense.getProcessedBy().getEmail() : null)
                .createdAt(dispense.getCreatedAt())
                .updatedAt(dispense.getUpdatedAt())
                .verifiedAt(dispense.getVerifiedAt())
                .readyAt(dispense.getReadyAt())
                .dispensedAt(dispense.getDispensedAt())
                .cancelledAt(dispense.getCancelledAt())
                .items(dispense.getItems().stream()
                        .map(item -> {
                            List<PharmacyDispenseDTO.PharmacyDispenseAllocationDTO> allocatedBatches = item.getAllocations().stream()
                                    .map(this::toAllocationDTO)
                                    .collect(Collectors.toList());

                            return PharmacyDispenseDTO.PharmacyDispenseItemDTO.builder()
                                    .id(item.getId())
                                    .prescriptionItemId(item.getPrescriptionItem() != null ? item.getPrescriptionItem().getId() : null)
                                    .medicationName(item.getMedicationName())
                                    .dosage(item.getDosage())
                                    .frequency(item.getFrequency())
                                    .durationDays(item.getDurationDays())
                                    .instructions(item.getInstructions())
                                    .quantityRequired(item.getQuantityRequired())
                                    .quantityAllocated(allocatedBatches.stream()
                                            .mapToInt(PharmacyDispenseDTO.PharmacyDispenseAllocationDTO::getQuantityAllocated)
                                            .sum())
                                    .allocatedBatches(allocatedBatches)
                                    .build();
                        })
                        .collect(Collectors.toList()))
                .build();
    }

    private PharmacyDispenseDTO.PharmacyDispenseAllocationDTO toAllocationDTO(RxDispenseAllocation allocation) {
        return PharmacyDispenseDTO.PharmacyDispenseAllocationDTO.builder()
                .id(allocation.getId())
                .inventoryBatchId(allocation.getInventoryBatch().getId())
                .batchNumber(allocation.getInventoryBatch().getBatchNumber())
                .facilityName(allocation.getInventoryBatch().getFacility() != null
                        ? allocation.getInventoryBatch().getFacility().getName()
                        : "All Facilities")
                .expiryDate(allocation.getInventoryBatch().getExpiryDate())
                .quantityAllocated(allocation.getQuantityAllocated())
                .build();
    }

    private int calculateRequiredQuantity(PrescriptionItem item) {
        int doseUnits = parseLeadingNumber(item.getDosage());
        int frequenciesPerDay = parseFrequency(item.getFrequency());
        int durationDays = item.getDurationDays() != null && item.getDurationDays() > 0 ? item.getDurationDays() : 1;
        return Math.max(1, doseUnits * frequenciesPerDay * durationDays);
    }

    private int parseLeadingNumber(String value) {
        if (value == null) {
            return 1;
        }

        String trimmed = value.trim();
        StringBuilder digits = new StringBuilder();
        for (int index = 0; index < trimmed.length(); index++) {
            char current = trimmed.charAt(index);
            if (Character.isDigit(current)) {
                digits.append(current);
            } else if (digits.length() > 0) {
                break;
            }
        }
        return digits.length() > 0 ? Integer.parseInt(digits.toString()) : 1;
    }

    private int parseFrequency(String value) {
        if (value == null) {
            return 1;
        }

        String normalized = value.trim().toLowerCase();
        if (normalized.contains("once")) {
            return 1;
        }
        if (normalized.contains("twice")) {
            return 2;
        }
        if (normalized.contains("thrice") || normalized.contains("three")) {
            return 3;
        }
        if (normalized.contains("four")) {
            return 4;
        }
        if (normalized.contains("daily")) {
            return 1;
        }
        if (normalized.contains("every 12")) {
            return 2;
        }
        if (normalized.contains("every 8")) {
            return 3;
        }
        if (normalized.contains("every 6")) {
            return 4;
        }

        return 1;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
