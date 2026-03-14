package com.hospital.service;

import com.hospital.dto.PrescriptionDTO;
import com.hospital.dto.PrescriptionRequest;
import com.hospital.entity.*;
import com.hospital.enums.AppointmentStatus;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ConflictException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.*;
import com.hospital.event.PrescriptionCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrescriptionService {
        private final PrescriptionRepository prescriptionRepository;
        private final AppointmentRepository appointmentRepository;
        private final DoctorRepository doctorRepository;
        private final MedicationRepository medicationRepository;
        private final RxDispenseRepository rxDispenseRepository;
        private final EmailService emailService;
        private final AuditLogService auditLogService;
        private final ApplicationEventPublisher eventPublisher;

        @Transactional
        public PrescriptionDTO createPrescription(Long userId, PrescriptionRequest request) {
                Doctor doctor = doctorRepository.findByUserId(userId)
                                .orElseThrow(() -> new NotFoundException("Doctor profile not found for this user"));

                Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                                .orElseThrow(() -> new NotFoundException("Appointment not found"));

                // Ensure this appointment belongs to this doctor
                if (!appointment.getDoctor().getId().equals(doctor.getId())) {
                        throw new BadRequestException("This appointment does not belong to you");
                }

                // Check if prescription already exists for this appointment
                if (prescriptionRepository.findByAppointmentId(appointment.getId()).isPresent()) {
                        throw new ConflictException("A prescription already exists for this appointment");
                }

                Prescription prescription = Prescription.builder()
                                .appointment(appointment)
                                .doctor(doctor)
                                .patientProfile(appointment.getPatientProfile())
                                .diagnosis(request.getDiagnosis())
                                .notes(request.getNotes())
                                .build();

                // Add items
                for (PrescriptionRequest.PrescriptionItemRequest itemReq : request.getItems()) {
                        Medication medication = medicationRepository.findById(itemReq.getMedicationId())
                                        .orElseThrow(() -> new NotFoundException(
                                                        "Medication not found: " + itemReq.getMedicationId()));

                        PrescriptionItem item = PrescriptionItem.builder()
                                        .prescription(prescription)
                                        .medication(medication)
                                        .medicationName(medication.getName())
                                        .dosage(itemReq.getDosage())
                                        .frequency(itemReq.getFrequency())
                                        .durationDays(itemReq.getDurationDays())
                                        .instructions(itemReq.getInstructions())
                                        .build();
                        prescription.getItems().add(item);
                }

                // Mark appointment as completed
                appointment.setStatus(AppointmentStatus.COMPLETED);
                appointmentRepository.save(appointment);

                Prescription saved = prescriptionRepository.save(prescription);
                auditLogService.logAction("CREATE", "Prescription", saved.getId(), "Doctor " + doctor.getFullName()
                                + " created a prescription for " + saved.getPatientProfile().getFullName());

                eventPublisher.publishEvent(new PrescriptionCreatedEvent(
                                this,
                                saved.getId(),
                                saved.getPatientProfile().getUser().getId()));

                return mapToDTO(saved);
        }

        public PrescriptionDTO getPrescriptionById(Long id) {
                return mapToDTO(prescriptionRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Prescription not found")));
        }

        public List<PrescriptionDTO> getPrescriptionsByDoctor(Long userId) {
                Doctor doctor = doctorRepository.findByUserId(userId)
                                .orElseThrow(() -> new NotFoundException("Doctor profile not found"));
                return prescriptionRepository.findByDoctorIdOrderByCreatedAtDesc(doctor.getId()).stream()
                                .map(this::mapToDTO).collect(Collectors.toList());
        }

        public List<PrescriptionDTO> getPrescriptionsByPatient(Long userId) {
                return prescriptionRepository.findByPatientProfileUserIdOrderByCreatedAtDesc(userId).stream()
                                .map(this::mapToDTO).collect(Collectors.toList());
        }

        public PrescriptionDTO getPrescriptionByAppointment(Long appointmentId) {
                return prescriptionRepository.findByAppointmentId(appointmentId)
                                .map(this::mapToDTO)
                                .orElse(null);
        }

        @Transactional
        public void sendPrescriptionEmail(Long prescriptionId) {
                Prescription prescription = prescriptionRepository.findById(prescriptionId)
                                .orElseThrow(() -> new NotFoundException("Prescription not found"));

                String patientEmail = prescription.getPatientProfile().getUser().getEmail();
                String patientName = prescription.getPatientProfile().getFullName();
                String doctorName = prescription.getDoctor().getFullName();

                // Build medication table HTML
                StringBuilder tableHtml = new StringBuilder();
                tableHtml.append(
                                "<table><tr><th>Medication</th><th>Dosage</th><th>Frequency</th><th>Duration</th><th>Instructions</th></tr>");
                for (PrescriptionItem item : prescription.getItems()) {
                        tableHtml.append("<tr>")
                                        .append("<td>").append(item.getMedicationName()).append("</td>")
                                        .append("<td>").append(item.getDosage()).append("</td>")
                                        .append("<td>").append(item.getFrequency()).append("</td>")
                                        .append("<td>").append(item.getDurationDays()).append(" days</td>")
                                        .append("<td>")
                                        .append(item.getInstructions() != null ? item.getInstructions() : "-")
                                        .append("</td>")
                                        .append("</tr>");
                }
                tableHtml.append("</table>");

                emailService.sendPrescriptionEmail(patientEmail, patientName, doctorName,
                                prescription.getDiagnosis(), tableHtml.toString());

                prescription.setEmailSent(true);
                prescriptionRepository.save(prescription);
        }

        private PrescriptionDTO mapToDTO(Prescription prescription) {
                List<PrescriptionDTO.PrescriptionItemDTO> itemDTOs = prescription.getItems().stream()
                                .map(item -> PrescriptionDTO.PrescriptionItemDTO.builder()
                                                .id(item.getId())
                                                .medicationId(item.getMedication().getId())
                                                .medicationName(item.getMedicationName())
                                                .dosage(item.getDosage())
                                                .frequency(item.getFrequency())
                                                .durationDays(item.getDurationDays())
                                                .instructions(item.getInstructions())
                                                .build())
                                .collect(Collectors.toList());

                return PrescriptionDTO.builder()
                                .id(prescription.getId())
                                .appointmentId(prescription.getAppointment().getId())
                                .bookingCode(prescription.getAppointment().getBookingCode())
                                .doctorId(prescription.getDoctor().getId())
                                .doctorName(prescription.getDoctor().getFullName())
                                .patientProfileId(prescription.getPatientProfile().getId())
                                .patientName(prescription.getPatientProfile().getFullName())
                                .diagnosis(prescription.getDiagnosis())
                                .notes(prescription.getNotes())
                                .emailSent(prescription.getEmailSent())
                                .pharmacyStatus(rxDispenseRepository.findByPrescriptionId(prescription.getId())
                                                .map(RxDispense::getStatus)
                                                .orElse(null))
                                .createdAt(prescription.getCreatedAt())
                                .items(itemDTOs)
                                .build();
        }
}
