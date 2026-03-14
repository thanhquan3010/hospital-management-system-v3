package com.hospital.service;

import com.hospital.dto.PharmacyInventoryAdjustmentRequest;
import com.hospital.dto.PharmacyInventoryBatchDTO;
import com.hospital.dto.PharmacyInventoryBatchRequest;
import com.hospital.dto.PharmacyInventoryOverviewDTO;
import com.hospital.dto.PharmacyInventoryTransferRequest;
import com.hospital.dto.PharmacyStockMovementDTO;
import com.hospital.entity.Facility;
import com.hospital.entity.Medication;
import com.hospital.entity.RxDispense;
import com.hospital.entity.RxDispenseAllocation;
import com.hospital.entity.RxDispenseItem;
import com.hospital.entity.RxInventoryBatch;
import com.hospital.entity.RxStockMovement;
import com.hospital.entity.User;
import com.hospital.enums.RxStockMovementType;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ConflictException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.FacilityRepository;
import com.hospital.repository.MedicationRepository;
import com.hospital.repository.RxInventoryBatchRepository;
import com.hospital.repository.RxStockMovementRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PharmacyInventoryService {

    private static final int DEFAULT_LOW_STOCK_THRESHOLD = 10;
    private static final int NEAR_EXPIRY_DAYS = 30;

    private final RxInventoryBatchRepository rxInventoryBatchRepository;
    private final RxStockMovementRepository rxStockMovementRepository;
    private final MedicationRepository medicationRepository;
    private final FacilityRepository facilityRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PharmacyInventoryOverviewDTO getOverview() {
        LocalDate today = LocalDate.now();
        return PharmacyInventoryOverviewDTO.builder()
                .totalBatches(rxInventoryBatchRepository.count())
                .totalUnitsOnHand(rxInventoryBatchRepository.sumQuantityOnHand())
                .lowStockBatches(rxInventoryBatchRepository.countLowStockBatches())
                .nearExpiryBatches(rxInventoryBatchRepository.countNearExpiryBatches(today, today.plusDays(NEAR_EXPIRY_DAYS)))
                .expiredBatches(rxInventoryBatchRepository.countExpiredBatches(today))
                .build();
    }

    @Transactional(readOnly = true)
    public List<PharmacyInventoryBatchDTO> getBatches() {
        return rxInventoryBatchRepository.findAllByOrderByExpiryDateAscCreatedAtDesc().stream()
                .map(this::toBatchDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PharmacyStockMovementDTO> getRecentMovements(RxStockMovementType movementType) {
        List<RxStockMovement> movements = movementType == null
                ? rxStockMovementRepository.findTop20ByOrderByCreatedAtDesc()
                : rxStockMovementRepository.findTop20ByMovementTypeOrderByCreatedAtDesc(movementType);

        return movements.stream()
                .map(this::toMovementDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PharmacyInventoryBatchDTO createBatch(Long actorUserId,
                                                 String actorEmail,
                                                 PharmacyInventoryBatchRequest request) {
        User actor = findUser(actorUserId);
        Medication medication = medicationRepository.findById(request.getMedicationId())
                .orElseThrow(() -> new NotFoundException("Medication not found"));
        Facility facility = findFacility(request.getFacilityId());

        RxInventoryBatch batch = RxInventoryBatch.builder()
                .medication(medication)
                .facility(facility)
                .createdBy(actor)
                .batchNumber(request.getBatchNumber().trim())
                .expiryDate(request.getExpiryDate())
                .quantityReceived(request.getQuantityReceived())
                .quantityOnHand(request.getQuantityReceived())
                .lowStockThreshold(resolveLowStockThreshold(request.getLowStockThreshold()))
                .build();

        RxInventoryBatch saved = rxInventoryBatchRepository.save(batch);

        createMovement(saved, null, null, actor, RxStockMovementType.RECEIPT,
                request.getQuantityReceived(),
                trimToNull(request.getNotes()));

        auditLogService.logAction(
                "CREATE_BATCH",
                "RxInventoryBatch",
                saved.getId(),
                "User " + actorEmail + " received batch " + saved.getBatchNumber()
                        + " for medication " + medication.getName()
                        + " with quantity " + saved.getQuantityOnHand());

        return toBatchDTO(saved);
    }

    @Transactional
    public PharmacyInventoryBatchDTO adjustBatch(Long batchId,
                                                 Long actorUserId,
                                                 String actorEmail,
                                                 PharmacyInventoryAdjustmentRequest request) {
        User actor = findUser(actorUserId);
        RxInventoryBatch batch = rxInventoryBatchRepository.findById(batchId)
                .orElseThrow(() -> new NotFoundException("Inventory batch not found"));

        boolean changed = false;
        Integer delta = request.getQuantityDelta();
        if (delta != null && delta != 0) {
            int nextQuantity = batch.getQuantityOnHand() + delta;
            if (nextQuantity < 0) {
                throw new ConflictException("Adjustment would reduce stock below zero");
            }
            batch.setQuantityOnHand(nextQuantity);
            createMovement(batch, null, null, actor, RxStockMovementType.ADJUSTMENT, delta, trimToNull(request.getNotes()));
            changed = true;
        }

        if (request.getLowStockThreshold() != null) {
            if (request.getLowStockThreshold() < 1) {
                throw new BadRequestException("Low-stock threshold must be at least 1");
            }
            batch.setLowStockThreshold(request.getLowStockThreshold());
            changed = true;
        }

        if (!changed) {
            throw new BadRequestException("Provide a quantity delta or low-stock threshold to update");
        }

        RxInventoryBatch saved = rxInventoryBatchRepository.save(batch);

        auditLogService.logAction(
                "ADJUST_BATCH",
                "RxInventoryBatch",
                saved.getId(),
                "User " + actorEmail + " adjusted batch " + saved.getBatchNumber()
                        + " to quantity " + saved.getQuantityOnHand());

        return toBatchDTO(saved);
    }

    @Transactional
    public PharmacyInventoryBatchDTO transferBatch(Long batchId,
                                                   Long actorUserId,
                                                   String actorEmail,
                                                   PharmacyInventoryTransferRequest request) {
        if (request.getQuantity() == null || request.getQuantity() < 1) {
            throw new BadRequestException("Transfer quantity must be at least 1");
        }

        User actor = findUser(actorUserId);
        RxInventoryBatch sourceBatch = rxInventoryBatchRepository.findById(batchId)
                .orElseThrow(() -> new NotFoundException("Inventory batch not found"));
        Facility targetFacility = findFacility(request.getTargetFacilityId());
        Long sourceFacilityId = sourceBatch.getFacility() != null ? sourceBatch.getFacility().getId() : null;

        if (sourceFacilityId != null && sourceFacilityId.equals(targetFacility.getId())) {
            throw new BadRequestException("Transfer target must be different from the source facility");
        }
        if (request.getQuantity() > sourceBatch.getQuantityOnHand()) {
            throw new ConflictException("Transfer quantity exceeds stock on hand");
        }

        sourceBatch.setQuantityOnHand(sourceBatch.getQuantityOnHand() - request.getQuantity());

        RxInventoryBatch destinationBatch = rxInventoryBatchRepository
                .findByMedicationIdAndFacilityIdAndBatchNumberAndExpiryDate(
                        sourceBatch.getMedication().getId(),
                        targetFacility.getId(),
                        sourceBatch.getBatchNumber(),
                        sourceBatch.getExpiryDate())
                .orElseGet(() -> RxInventoryBatch.builder()
                        .medication(sourceBatch.getMedication())
                        .facility(targetFacility)
                        .createdBy(actor)
                        .batchNumber(sourceBatch.getBatchNumber())
                        .expiryDate(sourceBatch.getExpiryDate())
                        .quantityReceived(0)
                        .quantityOnHand(0)
                        .lowStockThreshold(sourceBatch.getLowStockThreshold())
                        .build());

        destinationBatch.setQuantityReceived(destinationBatch.getQuantityReceived() + request.getQuantity());
        destinationBatch.setQuantityOnHand(destinationBatch.getQuantityOnHand() + request.getQuantity());
        destinationBatch.setLowStockThreshold(sourceBatch.getLowStockThreshold());
        destinationBatch = rxInventoryBatchRepository.save(destinationBatch);

        createMovement(sourceBatch, null, null, actor, RxStockMovementType.TRANSFER_OUT,
                -request.getQuantity(),
                buildMovementNote("Transferred to " + targetFacility.getName(), request.getNotes()));
        createMovement(destinationBatch, null, null, actor, RxStockMovementType.TRANSFER_IN,
                request.getQuantity(),
                buildMovementNote(
                        "Transferred from "
                                + (sourceBatch.getFacility() != null ? sourceBatch.getFacility().getName() : "All Facilities"),
                        request.getNotes()));

        RxInventoryBatch savedSourceBatch = rxInventoryBatchRepository.save(sourceBatch);

        auditLogService.logAction(
                "TRANSFER_BATCH",
                "RxInventoryBatch",
                savedSourceBatch.getId(),
                "User " + actorEmail + " transferred " + request.getQuantity()
                        + " units of batch " + sourceBatch.getBatchNumber()
                        + " to facility " + targetFacility.getName());

        return toBatchDTO(savedSourceBatch);
    }

    @Transactional
    public void allocateForDispense(RxDispense dispense, User actor, String actorEmail, String notes) {
        if (!dispense.getAllocations().isEmpty()) {
            return;
        }

        Long facilityId = dispense.getPrescription().getAppointment().getFacility() != null
                ? dispense.getPrescription().getAppointment().getFacility().getId()
                : null;

        List<RxDispenseAllocation> allocations = new ArrayList<>();

        for (RxDispenseItem item : dispense.getItems()) {
            if (item.getPrescriptionItem() == null || item.getPrescriptionItem().getMedication() == null) {
                throw new BadRequestException("Prescription item is missing medication information");
            }

            int remaining = item.getQuantityRequired() != null ? item.getQuantityRequired() : 1;
            List<RxInventoryBatch> candidateBatches = rxInventoryBatchRepository.findAllocatableBatches(
                    item.getPrescriptionItem().getMedication().getId(),
                    facilityId,
                    LocalDate.now());

            for (RxInventoryBatch batch : candidateBatches) {
                if (remaining <= 0) {
                    break;
                }

                int quantityFromBatch = Math.min(remaining, batch.getQuantityOnHand());
                if (quantityFromBatch <= 0) {
                    continue;
                }

                batch.setQuantityOnHand(batch.getQuantityOnHand() - quantityFromBatch);

                RxDispenseAllocation allocation = RxDispenseAllocation.builder()
                        .dispense(dispense)
                        .dispenseItem(item)
                        .inventoryBatch(batch)
                        .quantityAllocated(quantityFromBatch)
                        .build();

                allocations.add(allocation);
                item.getAllocations().add(allocation);

                createMovement(batch, dispense, item, actor, RxStockMovementType.ALLOCATION, -quantityFromBatch,
                        buildMovementNote("Allocated for pickup", notes));
                remaining -= quantityFromBatch;
            }

            if (remaining > 0) {
                throw new ConflictException("Insufficient stock to prepare "
                        + item.getMedicationName() + ". Missing " + remaining + " unit(s).");
            }
        }

        dispense.getAllocations().addAll(allocations);

        auditLogService.logAction(
                "ALLOCATE_STOCK",
                "RxDispense",
                dispense.getId(),
                "User " + actorEmail + " allocated FEFO stock for prescription "
                        + dispense.getPrescription().getId());
    }

    @Transactional
    public void releaseAllocationForCancelledDispense(RxDispense dispense, User actor, String actorEmail, String notes) {
        if (dispense.getAllocations().isEmpty()) {
            return;
        }

        List<RxDispenseAllocation> allocations = new ArrayList<>(dispense.getAllocations());
        for (RxDispenseAllocation allocation : allocations) {
            RxInventoryBatch batch = allocation.getInventoryBatch();
            batch.setQuantityOnHand(batch.getQuantityOnHand() + allocation.getQuantityAllocated());

            createMovement(batch, dispense, allocation.getDispenseItem(), actor, RxStockMovementType.RETURN,
                    allocation.getQuantityAllocated(),
                    buildMovementNote("Returned from cancelled fulfillment", notes));

            allocation.getDispenseItem().getAllocations().remove(allocation);
            dispense.getAllocations().remove(allocation);
        }

        auditLogService.logAction(
                "RETURN_STOCK",
                "RxDispense",
                dispense.getId(),
                "User " + actorEmail + " returned allocated stock for cancelled prescription "
                        + dispense.getPrescription().getId());
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private Facility findFacility(Long facilityId) {
        if (facilityId == null) {
            return null;
        }
        return facilityRepository.findById(facilityId)
                .orElseThrow(() -> new NotFoundException("Facility not found"));
    }

    private int resolveLowStockThreshold(Integer threshold) {
        return threshold != null && threshold > 0 ? threshold : DEFAULT_LOW_STOCK_THRESHOLD;
    }

    private void createMovement(RxInventoryBatch batch,
                                RxDispense dispense,
                                RxDispenseItem item,
                                User actor,
                                RxStockMovementType movementType,
                                int quantityChange,
                                String notes) {
        rxStockMovementRepository.save(RxStockMovement.builder()
                .inventoryBatch(batch)
                .dispense(dispense)
                .dispenseItem(item)
                .performedBy(actor)
                .movementType(movementType)
                .quantityChange(quantityChange)
                .resultingQuantityOnHand(batch.getQuantityOnHand())
                .notes(notes)
                .build());
    }

    private PharmacyInventoryBatchDTO toBatchDTO(RxInventoryBatch batch) {
        LocalDate today = LocalDate.now();
        boolean expired = batch.getExpiryDate().isBefore(today);
        boolean nearExpiry = !expired && !batch.getExpiryDate().isAfter(today.plusDays(NEAR_EXPIRY_DAYS));
        boolean lowStock = batch.getQuantityOnHand() > 0 && batch.getQuantityOnHand() <= batch.getLowStockThreshold();

        return PharmacyInventoryBatchDTO.builder()
                .id(batch.getId())
                .medicationId(batch.getMedication().getId())
                .medicationName(batch.getMedication().getName())
                .medicationUnit(batch.getMedication().getUnit())
                .facilityId(batch.getFacility() != null ? batch.getFacility().getId() : null)
                .facilityName(batch.getFacility() != null ? batch.getFacility().getName() : "All Facilities")
                .batchNumber(batch.getBatchNumber())
                .expiryDate(batch.getExpiryDate())
                .quantityReceived(batch.getQuantityReceived())
                .quantityOnHand(batch.getQuantityOnHand())
                .lowStockThreshold(batch.getLowStockThreshold())
                .lowStock(lowStock)
                .nearExpiry(nearExpiry)
                .expired(expired)
                .createdByEmail(batch.getCreatedBy() != null ? batch.getCreatedBy().getEmail() : null)
                .createdAt(batch.getCreatedAt())
                .updatedAt(batch.getUpdatedAt())
                .build();
    }

    private PharmacyStockMovementDTO toMovementDTO(RxStockMovement movement) {
        String referenceCode = null;
        if (movement.getDispense() != null && movement.getDispense().getPrescription() != null
                && movement.getDispense().getPrescription().getAppointment() != null) {
            referenceCode = movement.getDispense().getPrescription().getAppointment().getBookingCode();
        }

        return PharmacyStockMovementDTO.builder()
                .id(movement.getId())
                .batchId(movement.getInventoryBatch().getId())
                .medicationName(movement.getInventoryBatch().getMedication().getName())
                .medicationUnit(movement.getInventoryBatch().getMedication().getUnit())
                .batchNumber(movement.getInventoryBatch().getBatchNumber())
                .facilityName(movement.getInventoryBatch().getFacility() != null
                        ? movement.getInventoryBatch().getFacility().getName()
                        : "All Facilities")
                .movementType(movement.getMovementType())
                .quantityChange(movement.getQuantityChange())
                .resultingQuantityOnHand(movement.getResultingQuantityOnHand())
                .performedByEmail(movement.getPerformedBy() != null ? movement.getPerformedBy().getEmail() : null)
                .referenceCode(referenceCode)
                .notes(movement.getNotes())
                .createdAt(movement.getCreatedAt())
                .build();
    }

    private String buildMovementNote(String prefix, String notes) {
        String trimmed = trimToNull(notes);
        return trimmed != null ? prefix + ": " + trimmed : prefix;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
