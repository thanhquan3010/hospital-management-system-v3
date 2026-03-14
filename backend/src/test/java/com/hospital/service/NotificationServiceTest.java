package com.hospital.service;

import com.hospital.dto.NotificationDTO;
import com.hospital.entity.Notification;
import com.hospital.entity.User;
import com.hospital.enums.NotificationType;
import com.hospital.event.*;
import com.hospital.repository.NotificationRepository;
import com.hospital.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock private NotificationRepository notificationRepository;
    @Mock private UserRepository userRepository;
    @Mock private SimpMessagingTemplate messagingTemplate;

    @InjectMocks private NotificationService notificationService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("patient@example.com");
    }

    private void stubCreateNotification() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            n.setId(1L);
            n.setIsRead(false);
            return n;
        });
    }

    @Test
    void createNotification_Success() {
        stubCreateNotification();

        NotificationDTO result = notificationService.createNotification(
                1L, NotificationType.SYSTEM_ALERT, "Title", "Message", null, "TEST");

        assertNotNull(result);
        assertEquals("Title", result.getTitle());
        verify(messagingTemplate).convertAndSend(eq("/topic/notifications/1"), any(NotificationDTO.class));
    }

    @Test
    void handleAppointmentCreated_PublishesNotification() {
        stubCreateNotification();

        AppointmentCreatedEvent event = new AppointmentCreatedEvent(
                this, 100L, 1L, "Dr. Smith", LocalDate.now().toString());

        notificationService.handleAppointmentCreated(event);

        verify(notificationRepository).save(argThat(n ->
                n.getType() == NotificationType.APPOINTMENT_BOOKED
                        && n.getTitle().equals("Appointment Booked")));
    }

    @Test
    void handlePaymentCompleted_PublishesNotification() {
        stubCreateNotification();

        PaymentCompletedEvent event = new PaymentCompletedEvent(
                this, 200L, 1L, 500L, new BigDecimal("150.00"), "GATEWAY");

        notificationService.handlePaymentCompleted(event);

        verify(notificationRepository).save(argThat(n ->
                n.getType() == NotificationType.PAYMENT_COMPLETED));
    }

    @Test
    void handleLabResultAbnormal_NotifiesBothPatientAndDoctor() {
        stubCreateNotification();

        LabResultAbnormalEvent event = new LabResultAbnormalEvent(
                this, 300L, 1L, 2L, "Blood Sugar", "ABNORMAL");

        notificationService.handleLabResultAbnormal(event);

        verify(notificationRepository, times(2)).save(any(Notification.class));
    }

    @Test
    void handleStockLow_PublishesAlertNotification() {
        stubCreateNotification();
        when(userRepository.findByRoleIn(any())).thenReturn(java.util.List.of(user));

        StockLowEvent event = new StockLowEvent(
                this, "PHARMACY", 400L, "Paracetamol", 5, 20, 1L);

        notificationService.handleStockLow(event);

        verify(notificationRepository).save(argThat(n ->
                n.getType() == NotificationType.STOCK_LOW_ALERT
                        && n.getTitle().contains("Paracetamol")));
    }
}
