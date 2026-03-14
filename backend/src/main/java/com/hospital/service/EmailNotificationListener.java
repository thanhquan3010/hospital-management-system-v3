package com.hospital.service;

import com.hospital.entity.Appointment;
import com.hospital.entity.Doctor;
import com.hospital.entity.Invoice;
import com.hospital.entity.InvoiceItem;
import com.hospital.entity.MedicalRecord;
import com.hospital.entity.PatientProfile;
import com.hospital.entity.Payment;
import com.hospital.entity.Prescription;
import com.hospital.entity.PrescriptionItem;
import com.hospital.event.AppointmentCreatedEvent;
import com.hospital.event.PaymentCompletedEvent;
import com.hospital.event.PrescriptionCreatedEvent;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.InvoiceRepository;
import com.hospital.repository.MedicalRecordRepository;
import com.hospital.repository.PaymentRepository;
import com.hospital.repository.PrescriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationListener {

    private final EmailService emailService;
    private final PrescriptionService prescriptionService;
    private final AppointmentRepository appointmentRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    @EventListener
    @Async
    public void handleAppointmentCreated(AppointmentCreatedEvent event) {
        appointmentRepository.findById(event.getAppointmentId()).ifPresent(appointment -> {
            PatientProfile patient = appointment.getPatientProfile();
            Doctor doctor = appointment.getDoctor();

            emailService.sendAppointmentConfirmation(
                    patient.getUser().getEmail(),
                    patient.getFullName(),
                    doctor.getFullName(),
                    appointment.getDepartment().getName(),
                    appointment.getAppointmentDate(),
                    appointment.getSlot().getSlotStart() + " - " + appointment.getSlot().getSlotEnd(),
                    appointment.getBookingCode()
            );
            log.info("Sent appointment confirmation email for booking {}", appointment.getBookingCode());
        });
    }

    @EventListener
    @Async
    public void handlePrescriptionCreated(PrescriptionCreatedEvent event) {
        log.info("Triggering prescription email for prescription ID {}", event.getPrescriptionId());
        prescriptionService.sendPrescriptionEmail(event.getPrescriptionId());
    }

    @EventListener
    @Async
    public void handlePaymentCompleted(PaymentCompletedEvent event) {
        paymentRepository.findById(event.getPaymentId()).ifPresent(payment -> {
            Appointment appointment = payment.getAppointment();
            if (appointment == null) {
                return;
            }

            PatientProfile patient = appointment.getPatientProfile();
            invoiceRepository.findByAppointmentId(appointment.getId()).ifPresent(invoice -> {
                emailService.sendPaymentReceipt(
                        patient.getUser().getEmail(),
                        patient.getFullName(),
                        invoice.getInvoiceNumber(),
                        payment.getAmount(),
                        payment.getMethod().name(),
                        payment.getTransactionRef()
                );
                log.info("Sent payment receipt email for transaction {}", payment.getTransactionRef());

                sendPostVisitSummaryEmail(patient.getUser().getEmail(), patient, appointment, payment, invoice);
            });
        });
    }

    private void sendPostVisitSummaryEmail(String patientEmail, PatientProfile patient,
            Appointment appointment, Payment payment, Invoice invoice) {
        emailService.sendPostVisitSummary(
                patientEmail,
                patient.getFullName(),
                appointment.getDoctor().getFullName(),
                invoice.getInvoiceNumber(),
                payment.getTransactionRef(),
                buildInvoiceHtml(invoice),
                buildPrescriptionHtml(appointment.getId()),
                buildAdviceSummary(appointment.getId())
        );
        log.info("Sent post-visit summary email for appointment {}", appointment.getId());
    }

    private String buildInvoiceHtml(Invoice invoice) {
        StringBuilder builder = new StringBuilder();
        builder.append("<table><tr><th>Description</th><th>Qty</th><th>Unit Price</th><th>Amount</th></tr>");
        for (InvoiceItem item : invoice.getItems()) {
            builder.append("<tr>")
                    .append("<td>").append(escapeHtml(item.getDescription())).append("</td>")
                    .append("<td>").append(item.getQuantity()).append("</td>")
                    .append("<td>").append(item.getUnitPrice()).append("</td>")
                    .append("<td>").append(item.getAmount()).append("</td>")
                    .append("</tr>");
        }
        builder.append("</table>");
        return builder.toString();
    }

    private String buildPrescriptionHtml(Long appointmentId) {
        return prescriptionRepository.findByAppointmentId(appointmentId)
                .map(this::toPrescriptionHtml)
                .orElse("<p>No medication was issued for this visit.</p>");
    }

    private String toPrescriptionHtml(Prescription prescription) {
        StringBuilder builder = new StringBuilder();
        builder.append("<table><tr><th>Medication</th><th>Dosage</th><th>Frequency</th><th>Duration</th><th>Instructions</th></tr>");
        for (PrescriptionItem item : prescription.getItems()) {
            builder.append("<tr>")
                    .append("<td>").append(escapeHtml(item.getMedicationName())).append("</td>")
                    .append("<td>").append(escapeHtml(item.getDosage())).append("</td>")
                    .append("<td>").append(escapeHtml(item.getFrequency())).append("</td>")
                    .append("<td>").append(item.getDurationDays()).append(" days</td>")
                    .append("<td>").append(item.getInstructions() != null ? escapeHtml(item.getInstructions()) : "-").append("</td>")
                    .append("</tr>");
        }
        builder.append("</table>");
        return builder.toString();
    }

    private String buildAdviceSummary(Long appointmentId) {
        return medicalRecordRepository.findFirstByAppointmentIdOrderByCreatedAtDesc(appointmentId)
                .map(this::extractAdvice)
                .orElse("Continue following the treatment plan from your care team and contact the hospital if symptoms worsen.");
    }

    private String extractAdvice(MedicalRecord record) {
        if (record.getNotes() != null && !record.getNotes().isBlank()) {
            return record.getNotes().trim();
        }
        if (record.getVisitSummary() != null && !record.getVisitSummary().isBlank()) {
            return record.getVisitSummary().trim();
        }
        if (record.getDiagnosis() != null && !record.getDiagnosis().isBlank()) {
            return record.getDiagnosis().trim();
        }
        return "Continue following the treatment plan from your care team and contact the hospital if symptoms worsen.";
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
