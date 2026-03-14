package com.hospital.service;

import com.hospital.dto.PaymentDTO;
import com.hospital.dto.PaymentRequest;
import com.hospital.entity.Appointment;
import com.hospital.entity.Invoice;
import com.hospital.entity.Payment;
import com.hospital.enums.PaymentMethod;
import com.hospital.enums.PaymentStatus;
import com.hospital.exception.BadRequestException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.InvoiceRepository;
import com.hospital.repository.PaymentRepository;
import com.hospital.service.gateway.PaymentGateway;
import com.hospital.event.PaymentCompletedEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentGateway paymentGateway;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public PaymentDTO createPayment(Long userId, PaymentRequest request) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (!appointment.getPatientProfile().getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only create payments for your own appointments");
        }

        // Check if payment already exists
        if (paymentRepository.findByAppointmentId(appointment.getId()).isPresent()) {
            throw new RuntimeException("Payment already exists for this appointment");
        }

        Invoice invoice = invoiceRepository.findByAppointmentId(appointment.getId())
                .orElseThrow(() -> new BadRequestException("An invoice is required before payment"));

        if (invoice.getTotalAmount() == null) {
            throw new BadRequestException("Invoice total is missing for this appointment");
        }

        if (request.getAmount() != null && invoice.getTotalAmount().compareTo(request.getAmount()) != 0) {
            throw new BadRequestException("Payment amount does not match invoice total");
        }

        PaymentStatus status;
        LocalDateTime paidAt = null;
        String transactionRef = null;

        if (request.getMethod() == PaymentMethod.ONLINE) {
            // Initiate via payment gateway
            status = PaymentStatus.PROCESSING;
            transactionRef = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } else if (request.getMethod() == PaymentMethod.AT_COUNTER) {
            status = PaymentStatus.PAY_AT_COUNTER;
        } else {
            // BANK_TRANSFER
            status = PaymentStatus.PENDING_PAYMENT;
            transactionRef = "BT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }

        Payment payment = Payment.builder()
                .appointment(appointment)
                .amount(invoice.getTotalAmount())
                .method(request.getMethod())
                .status(status)
                .paidAt(paidAt)
                .transactionRef(transactionRef)
                .build();

        // Update appointment payment status
        appointment.setPaymentStatus(status);
        appointmentRepository.save(appointment);

        payment = paymentRepository.save(payment);

        // If online, process via gateway
        if (request.getMethod() == PaymentMethod.ONLINE) {
            payment = processGatewayPayment(payment);
        }

        return mapToDTO(payment);
    }

    @Transactional
    public PaymentDTO initiateGatewayPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.PENDING_PAYMENT
                && payment.getStatus() != PaymentStatus.PAYMENT_FAILED) {
            throw new RuntimeException("Payment cannot be initiated in current state: " + payment.getStatus());
        }

        payment.setStatus(PaymentStatus.PROCESSING);
        payment = paymentRepository.save(payment);

        return mapToDTO(processGatewayPayment(payment));
    }

    private Payment processGatewayPayment(Payment payment) {
        try {
            Map<String, Object> result = paymentGateway.initiatePayment(
                    payment.getAmount(),
                    "Appointment payment #" + payment.getAppointment().getBookingCode(),
                    payment.getTransactionRef()
            );

            boolean success = (Boolean) result.getOrDefault("success", false);
            String gatewayRef = (String) result.getOrDefault("transactionRef", payment.getTransactionRef());

            if (success) {
                payment.setStatus(PaymentStatus.PAID);
                payment.setPaidAt(LocalDateTime.now());
                payment.setTransactionRef(gatewayRef);
                log.info("Payment {} succeeded via {} gateway", payment.getId(), paymentGateway.getGatewayName());
                publishPaymentCompleted(payment);
            } else {
                payment.setStatus(PaymentStatus.PAYMENT_FAILED);
                String gatewayMessage = (String) result.getOrDefault("message", "Payment failed");
                log.warn("Payment {} failed via {} gateway: {}", payment.getId(), paymentGateway.getGatewayName(), gatewayMessage);
            }

            // Update appointment
            payment.getAppointment().setPaymentStatus(payment.getStatus());
            appointmentRepository.save(payment.getAppointment());

            return paymentRepository.save(payment);
        } catch (Exception e) {
            log.error("Gateway error for payment {}: {}", payment.getId(), e.getMessage());
            payment.setStatus(PaymentStatus.PAYMENT_FAILED);
            payment.getAppointment().setPaymentStatus(PaymentStatus.PAYMENT_FAILED);
            appointmentRepository.save(payment.getAppointment());
            return paymentRepository.save(payment);
        }
    }

    @Transactional
    public PaymentDTO confirmCounterPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.PAY_AT_COUNTER) {
            throw new RuntimeException("Only AT_COUNTER payments can be confirmed this way");
        }

        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        payment.setTransactionRef("CTR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        // Update appointment
        payment.getAppointment().setPaymentStatus(PaymentStatus.PAID);
        appointmentRepository.save(payment.getAppointment());

        Payment saved = paymentRepository.save(payment);
        publishPaymentCompleted(saved);
        return mapToDTO(saved);
    }

    @Transactional
    public PaymentDTO refundPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new RuntimeException("Only PAID payments can be refunded");
        }

        // Process refund via gateway
        Map<String, Object> result = paymentGateway.refundPayment(payment.getTransactionRef(), payment.getAmount());
        boolean success = (Boolean) result.getOrDefault("success", false);

        if (success) {
            payment.setStatus(PaymentStatus.REFUNDED);
            payment.getAppointment().setPaymentStatus(PaymentStatus.REFUNDED);
            appointmentRepository.save(payment.getAppointment());
            log.info("Payment {} refunded successfully", paymentId);
        } else {
            throw new RuntimeException("Refund failed for payment " + paymentId);
        }

        return mapToDTO(paymentRepository.save(payment));
    }

    public PaymentDTO getPaymentByAppointment(Long appointmentId) {
        return paymentRepository.findByAppointmentId(appointmentId)
                .map(this::mapToDTO)
                .orElse(null);
    }

    public PaymentDTO getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }

    public List<PaymentDTO> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    private PaymentDTO mapToDTO(Payment payment) {
        return PaymentDTO.builder()
                .id(payment.getId())
                .appointmentId(payment.getAppointment().getId())
                .bookingCode(payment.getAppointment().getBookingCode())
                .patientName(payment.getAppointment().getPatientProfile().getFullName())
                .amount(payment.getAmount())
                .method(payment.getMethod())
                .status(payment.getStatus())
                .paidAt(payment.getPaidAt())
                .transactionRef(payment.getTransactionRef())
                .build();
    }

    private void publishPaymentCompleted(Payment payment) {
        eventPublisher.publishEvent(new PaymentCompletedEvent(
                this,
                payment.getId(),
                payment.getAppointment().getPatientProfile().getUser().getId(),
                null, // invoiceId – linked via appointment
                payment.getAmount(),
                payment.getMethod().name()));
    }
}
