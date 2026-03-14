package com.hospital.service;

import com.hospital.dto.InvoiceDTO;
import com.hospital.dto.InvoiceRequest;
import com.hospital.entity.*;
import com.hospital.enums.InvoiceStatus;
import com.hospital.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public InvoiceDTO createInvoice(InvoiceRequest request) {
        PatientProfile patient = patientProfileRepository.findById(request.getPatientProfileId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        // Calculate totals
        BigDecimal subtotal = BigDecimal.ZERO;
        for (InvoiceRequest.InvoiceItemRequest item : request.getItems()) {
            BigDecimal itemAmount = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(itemAmount);
        }

        BigDecimal tax = request.getTax() != null ? request.getTax() : BigDecimal.ZERO;
        BigDecimal discount = request.getDiscount() != null ? request.getDiscount() : BigDecimal.ZERO;
        BigDecimal totalAmount = subtotal.add(tax).subtract(discount);

        String invoiceNumber = "INV-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + "-" + (int) (Math.random() * 1000);

        Invoice invoice = Invoice.builder()
                .patientProfile(patient)
                .invoiceNumber(invoiceNumber)
                .subtotal(subtotal)
                .tax(tax)
                .discount(discount)
                .totalAmount(totalAmount)
                .status(InvoiceStatus.DRAFT)
                .notes(request.getNotes())
                .build();

        if (request.getAppointmentId() != null) {
            Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));
            invoice.setAppointment(appointment);
        }

        // Save invoice first
        invoice = invoiceRepository.save(invoice);

        // Add items
        for (InvoiceRequest.InvoiceItemRequest itemReq : request.getItems()) {
            BigDecimal amount = itemReq.getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            InvoiceItem item = InvoiceItem.builder()
                    .invoice(invoice)
                    .description(itemReq.getDescription())
                    .quantity(itemReq.getQuantity())
                    .unitPrice(itemReq.getUnitPrice())
                    .amount(amount)
                    .build();
            invoice.getItems().add(item);
        }

        return toDTO(invoiceRepository.save(invoice));
    }

    public List<InvoiceDTO> getAllInvoices() {
        return invoiceRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<InvoiceDTO> getByPatient(Long patientProfileId) {
        return invoiceRepository.findByPatientProfileIdOrderByCreatedAtDesc(patientProfileId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<InvoiceDTO> getByUserId(Long userId) {
        return invoiceRepository.findByPatientProfileUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public InvoiceDTO getByAppointment(Long appointmentId) {
        return invoiceRepository.findByAppointmentId(appointmentId)
                .map(this::toDTO)
                .orElse(null);
    }

    public InvoiceDTO getById(Long id) {
        return toDTO(invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found")));
    }

    @Transactional
    public InvoiceDTO updateStatus(Long invoiceId, InvoiceStatus status) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));
        invoice.setStatus(status);
        return toDTO(invoiceRepository.save(invoice));
    }

    private InvoiceDTO toDTO(Invoice inv) {
        List<InvoiceDTO.InvoiceItemDTO> itemDTOs = inv.getItems().stream()
                .map(item -> InvoiceDTO.InvoiceItemDTO.builder()
                        .id(item.getId())
                        .description(item.getDescription())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .amount(item.getAmount())
                        .build())
                .collect(Collectors.toList());

        return InvoiceDTO.builder()
                .id(inv.getId())
                .appointmentId(inv.getAppointment() != null ? inv.getAppointment().getId() : null)
                .patientProfileId(inv.getPatientProfile().getId())
                .patientName(inv.getPatientProfile().getFullName())
                .invoiceNumber(inv.getInvoiceNumber())
                .subtotal(inv.getSubtotal())
                .tax(inv.getTax())
                .discount(inv.getDiscount())
                .totalAmount(inv.getTotalAmount())
                .status(inv.getStatus())
                .notes(inv.getNotes())
                .items(itemDTOs)
                .createdAt(inv.getCreatedAt())
                .build();
    }
}
