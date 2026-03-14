package com.hospital.controller;

import com.hospital.dto.PaymentDTO;
import com.hospital.dto.PaymentRequest;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.isAppointmentOwner(#request.appointmentId)")
    public ResponseEntity<PaymentDTO> createPayment(@Valid @RequestBody PaymentRequest request,
                                                    Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(paymentService.createPayment(userDetails.getId(), request));
    }

    @PostMapping("/{id}/initiate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.canAccessPayment(#id)")
    public ResponseEntity<PaymentDTO> initiatePayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.initiateGatewayPayment(id));
    }

    @PatchMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<PaymentDTO> confirmCounterPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.confirmCounterPayment(id));
    }

    @PostMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentDTO> refundPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.refundPayment(id));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.canAccessPayment(#id)")
    public ResponseEntity<PaymentDTO> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @GetMapping("/{id}/receipt")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.canAccessPayment(#id)")
    public ResponseEntity<PaymentDTO> getReceipt(@PathVariable Long id) {
        PaymentDTO payment = paymentService.getPaymentById(id);
        if (payment.getStatus() != com.hospital.enums.PaymentStatus.PAID
                && payment.getStatus() != com.hospital.enums.PaymentStatus.REFUNDED) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(payment);
    }

    @GetMapping("/appointment/{appointmentId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.isAppointmentOwner(#appointmentId)")
    public ResponseEntity<PaymentDTO> getPaymentByAppointment(@PathVariable Long appointmentId) {
        PaymentDTO dto = paymentService.getPaymentByAppointment(appointmentId);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<PaymentDTO>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }
}
