package com.hospital.service;

import com.hospital.dto.PaymentDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.PatientProfile;
import com.hospital.entity.Payment;
import com.hospital.enums.PaymentStatus;
import com.hospital.enums.PaymentMethod;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.PaymentRepository;
import com.hospital.service.gateway.PaymentGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private PaymentGateway paymentGateway;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private PaymentService paymentService;

    private Appointment appointment;
    private Payment payment;

    @BeforeEach
    void setUp() {
        PatientProfile p = new PatientProfile();
        p.setId(1L);
        p.setFullName("Test Patient");

        com.hospital.entity.User user = new com.hospital.entity.User();
        user.setId(1L);
        p.setUser(user);

        appointment = new Appointment();
        appointment.setId(10L);
        appointment.setPatientProfile(p);

        payment = Payment.builder()
                .id(100L)
                .appointment(appointment)
                .amount(new BigDecimal("150.00"))
                .method(com.hospital.enums.PaymentMethod.AT_COUNTER)
                .status(PaymentStatus.PAY_AT_COUNTER)
                .build();
    }

    @Test
    void confirmPayment_Success() {
        when(paymentRepository.findById(100L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(appointment);

        PaymentDTO result = paymentService.confirmCounterPayment(100L);

        assertNotNull(result);
        assertEquals(PaymentStatus.PAID, result.getStatus());
        assertNotNull(result.getTransactionRef());
        assertNotNull(result.getPaidAt());

        verify(paymentRepository, times(1)).save(payment);
    }
}
