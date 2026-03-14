package com.hospital.service;

import com.hospital.dto.NotificationDTO;
import com.hospital.entity.Notification;
import com.hospital.entity.User;
import com.hospital.enums.NotificationType;
import com.hospital.enums.Role;
import com.hospital.event.AppointmentCreatedEvent;
import com.hospital.event.CheckInCompletedEvent;
import com.hospital.event.CredentialExpiringEvent;
import com.hospital.event.LabResultAbnormalEvent;
import com.hospital.event.LabResultCreatedEvent;
import com.hospital.event.MedicalRecordUpdatedEvent;
import com.hospital.event.PaymentCompletedEvent;
import com.hospital.event.PrescriptionCreatedEvent;
import com.hospital.event.QueuePositionChangedEvent;
import com.hospital.event.StockLowEvent;
import com.hospital.exception.ForbiddenException;
import com.hospital.repository.NotificationRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationDTO createNotification(Long userId, NotificationType type, String title, String message,
            Long referenceId, String referenceType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .message(message)
                .referenceId(referenceId)
                .referenceType(referenceType)
                .build();

        NotificationDTO dto = toDTO(notificationRepository.save(notification));
        messagingTemplate.convertAndSend("/topic/notifications/" + userId, dto);
        return dto;
    }

    public List<NotificationDTO> getByUserId(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public NotificationDTO markAsRead(Long notificationId, Long currentUserId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        if (!notification.getUser().getId().equals(currentUserId)) {
            throw new ForbiddenException("You can only modify your own notifications");
        }
        notification.setIsRead(true);
        return toDTO(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }

    private NotificationDTO toDTO(Notification n) {
        return NotificationDTO.builder()
                .id(n.getId())
                .type(n.getType())
                .title(n.getTitle())
                .message(n.getMessage())
                .isRead(n.getIsRead())
                .referenceId(n.getReferenceId())
                .referenceType(n.getReferenceType())
                .createdAt(n.getCreatedAt())
                .build();
    }

    @EventListener
    public void handleAppointmentCreated(AppointmentCreatedEvent event) {
        createNotification(
                event.getPatientUserId(),
                NotificationType.APPOINTMENT_BOOKED,
                "Appointment Booked",
                "Your appointment with " + event.getDoctorName() + " on " + event.getAppointmentDate()
                        + " has been booked successfully.",
                event.getAppointmentId(),
                "APPOINTMENT");
    }

    @EventListener
    public void handleCheckInCompleted(CheckInCompletedEvent event) {
        createNotification(
                event.getPatientUserId(),
                NotificationType.SYSTEM_ALERT,
                "Check-In Complete",
                "You are now checked in. Your queue number is " + event.getQueueNumber() + ".",
                event.getQueueTicketId(),
                "QUEUE");
    }

    @EventListener
    public void handleLabResultCreated(LabResultCreatedEvent event) {
        createNotification(
                event.getPatientUserId(),
                NotificationType.LAB_RESULT_READY,
                "Lab Result Ready",
                "Your results for " + event.getTestName() + " are now available to view.",
                event.getResultId(),
                "LAB_RESULT");
    }

    @EventListener
    public void handlePrescriptionCreated(PrescriptionCreatedEvent event) {
        createNotification(
                event.getPatientUserId(),
                NotificationType.PRESCRIPTION_READY,
                "New Prescription",
                "A new prescription has been added to your profile.",
                event.getPrescriptionId(),
                "PRESCRIPTION");
    }

    @EventListener
    public void handleQueuePositionChanged(QueuePositionChangedEvent event) {
        String message;
        if (event.getEstimatedWaitMinutes() != null && event.getEstimatedWaitMinutes() <= 5) {
            message = "Your turn is coming up! Estimated wait: ~" + event.getEstimatedWaitMinutes() + " min.";
        } else {
            message = "Queue update: you are now #" + event.getCurrentPosition()
                    + ". Estimated wait: ~" + event.getEstimatedWaitMinutes() + " min.";
        }
        createNotification(
                event.getPatientUserId(),
                NotificationType.QUEUE_POSITION_UPDATE,
                "Queue Position Update",
                message,
                event.getQueueTicketId(),
                "QUEUE");
    }

    @EventListener
    public void handleMedicalRecordUpdated(MedicalRecordUpdatedEvent event) {
        createNotification(
                event.getPatientUserId(),
                NotificationType.MEDICAL_RECORD_UPDATED,
                "Medical Record Updated",
                "Your medical record has been updated with new clinical information.",
                event.getRecordId(),
                "MEDICAL_RECORD");
    }

    @EventListener
    public void handleLabResultAbnormal(LabResultAbnormalEvent event) {
        createNotification(
                event.getPatientUserId(),
                NotificationType.LAB_RESULT_ABNORMAL,
                "Abnormal Lab Result",
                "Your results for " + event.getTestName()
                        + " require attention. Please follow up with your doctor.",
                event.getResultId(),
                "LAB_RESULT");

        if (event.getDoctorId() != null) {
            createNotification(
                    event.getDoctorId(),
                    NotificationType.LAB_RESULT_ABNORMAL,
                    "Abnormal Lab Result - Patient Alert",
                    "Patient lab result for " + event.getTestName()
                            + " has been flagged as abnormal. Follow-up may be needed.",
                    event.getResultId(),
                    "LAB_RESULT");
        }
    }

    @EventListener
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        createNotification(
                event.getPatientUserId(),
                NotificationType.PAYMENT_COMPLETED,
                "Payment Confirmed",
                "Your payment of " + event.getAmount() + " has been successfully processed.",
                event.getPaymentId(),
                "PAYMENT");
    }

    @EventListener
    public void handleCredentialExpiring(CredentialExpiringEvent event) {
        String title = event.isAlreadyExpired() ? "Credential Expired" : "Credential Expiring Soon";
        String message = event.isAlreadyExpired()
                ? "Your " + event.getCredentialType() + " credential has expired. Scheduling may be restricted."
                : "Your " + event.getCredentialType() + " credential expires on " + event.getExpiryDate()
                        + ". Please renew promptly.";
        createNotification(
                event.getStaffUserId(),
                NotificationType.CREDENTIAL_EXPIRING,
                title,
                message,
                event.getCredentialId(),
                "CREDENTIAL");
    }

    @EventListener
    public void handleStockLow(StockLowEvent event) {
        String title = "Low Stock Alert: " + event.getItemName();
        String message = "Stock for " + event.getItemName() + " (" + event.getDomain()
                + ") is at " + event.getCurrentQuantity()
                + " units, below par level of " + event.getParLevel() + ".";

        userRepository.findByRoleIn(List.of(Role.ADMIN, Role.STAFF)).stream()
                .map(User::getId)
                .distinct()
                .forEach(userId -> createNotification(
                        userId,
                        NotificationType.STOCK_LOW_ALERT,
                        title,
                        message,
                        event.getItemId(),
                        event.getDomain() + "_ITEM"));
    }
}
