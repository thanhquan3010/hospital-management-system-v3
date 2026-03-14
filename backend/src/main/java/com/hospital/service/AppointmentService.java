package com.hospital.service;

import com.hospital.dto.AppointmentDTO;
import com.hospital.dto.AppointmentRequest;
import com.hospital.entity.*;
import com.hospital.enums.AppointmentStatus;
import com.hospital.enums.PaymentStatus;
import com.hospital.enums.SlotStatus;
import com.hospital.repository.*;
import com.hospital.event.AppointmentCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {
    private final AppointmentRepository appointmentRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final AppointmentSlotRepository appointmentSlotRepository;
    private final AuditLogService auditLogService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public AppointmentDTO bookAppointment(Long userId, AppointmentRequest request) {
        PatientProfile profile = patientProfileRepository.findById(request.getPatientProfileId())
                .orElseThrow(() -> new RuntimeException("Patient Profile not found"));

        // Ensure profile belongs to user
        if (!profile.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized profile access");
        }

        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        AppointmentSlot slot = appointmentSlotRepository.findById(request.getSlotId())
                .orElseThrow(() -> new RuntimeException("Slot not found"));

        if (!slot.getDoctorSchedule().getDoctor().getId().equals(doctor.getId())) {
            throw new RuntimeException("Selected slot does not belong to the chosen doctor");
        }

        if (!slot.getDoctorSchedule().getWorkDate().equals(request.getAppointmentDate())) {
            throw new RuntimeException("Selected slot does not match the appointment date");
        }

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new RuntimeException("Slot is no longer available");
        }

        // Update slot
        slot.setBookedCount(slot.getBookedCount() + 1);
        if (slot.getBookedCount() >= slot.getQuota()) {
            slot.setStatus(SlotStatus.FULL);
        }
        appointmentSlotRepository.save(slot);

        String bookingCode = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Appointment appointment = Appointment.builder()
                .patientProfile(profile)
                .doctor(doctor)
                .department(department)
                .slot(slot)
                .appointmentDate(request.getAppointmentDate())
                .bookingCode(bookingCode)
                .reason(trimToNull(request.getReason()))
                .status(AppointmentStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING_PAYMENT)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        auditLogService.logAction("CREATE", "Appointment", saved.getId(),
                "Patient " + profile.getFullName() + " booked an appointment with " + doctor.getFullName());

        eventPublisher.publishEvent(new AppointmentCreatedEvent(
                this,
                saved.getId(),
                profile.getUser().getId(),
                doctor.getFullName(),
                saved.getAppointmentDate().toString()));

        return mapToDTO(saved);
    }

    public List<AppointmentDTO> getMyAppointments(Long userId) {
        return appointmentRepository.findByPatientProfileUserId(userId).stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<AppointmentDTO> getAllAppointments() {
        return appointmentRepository.findAll().stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public AppointmentDTO getAppointmentById(Long id) {
        return mapToDTO(appointmentRepository.findById(id).orElseThrow());
    }

    @Transactional
    public AppointmentDTO updateStatus(Long id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow();
        appointment.setStatus(status);

        // If cancelled, free up schedule slot
        if (status == AppointmentStatus.CANCELLED) {
            AppointmentSlot slot = appointment.getSlot();
            slot.setBookedCount(slot.getBookedCount() - 1);
            if (slot.getBookedCount() < slot.getQuota()) {
                slot.setStatus(SlotStatus.AVAILABLE);
            }
            appointmentSlotRepository.save(slot);
        }

        Appointment saved = appointmentRepository.save(appointment);
        auditLogService.logAction("UPDATE", "Appointment", saved.getId(),
                "Appointment status changed to " + status.name());
        return mapToDTO(saved);
    }

    private AppointmentDTO mapToDTO(Appointment appointment) {
        return AppointmentDTO.builder()
                .id(appointment.getId())
                .patientProfileId(appointment.getPatientProfile().getId())
                .patientName(appointment.getPatientProfile().getFullName())
                .doctorId(appointment.getDoctor().getId())
                .doctorName(appointment.getDoctor().getFullName())
                .doctorSpecialty(appointment.getDoctor().getSpecialty())
                .departmentId(appointment.getDepartment().getId())
                .departmentName(appointment.getDepartment().getName())
                .slotId(appointment.getSlot().getId())
                .slotStart(appointment.getSlot().getSlotStart())
                .slotEnd(appointment.getSlot().getSlotEnd())
                .appointmentDate(appointment.getAppointmentDate())
                .bookingCode(appointment.getBookingCode())
                .reason(appointment.getReason())
                .status(appointment.getStatus())
                .paymentStatus(appointment.getPaymentStatus())
                .createdAt(appointment.getCreatedAt())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
