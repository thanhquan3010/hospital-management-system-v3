package com.hospital.service;

import com.hospital.dto.TelemedicineSessionDTO;
import com.hospital.dto.TelemedicineSessionRequest;
import com.hospital.entity.Appointment;
import com.hospital.entity.TelemedicineSession;
import com.hospital.enums.SessionStatus;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.TelemedicineSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Honest Name: External Link Session Manager
 * Note: Stores and manages session state with external UUID links, no native
 * video capabilities.
 */
@Service
@RequiredArgsConstructor
public class TelemedicineService {

    private final TelemedicineSessionRepository sessionRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public TelemedicineSessionDTO createSession(TelemedicineSessionRequest request) {
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        if (sessionRepository.findByAppointmentId(appointment.getId()).size() > 0) {
            throw new RuntimeException("Telemedicine session already exists for this appointment");
        }

        TelemedicineSession session = TelemedicineSession.builder()
                .appointment(appointment)
                .doctor(appointment.getDoctor())
                .patientProfile(appointment.getPatientProfile())
                .sessionUrl(UUID.randomUUID().toString())
                .scheduledAt(request.getScheduledAt())
                .notes(request.getNotes())
                .status(SessionStatus.SCHEDULED)
                .build();

        return toDTO(sessionRepository.save(session));
    }

    public List<TelemedicineSessionDTO> getByDoctor(Long doctorId) {
        return sessionRepository.findByDoctorIdOrderByScheduledAtDesc(doctorId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<TelemedicineSessionDTO> getByPatient(Long patientProfileId) {
        return sessionRepository.findByPatientProfileIdOrderByScheduledAtDesc(patientProfileId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public TelemedicineSessionDTO getById(Long id) {
        return toDTO(sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found")));
    }

    @Transactional
    public TelemedicineSessionDTO joinSession(Long id) {
        TelemedicineSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (session.getStatus() == SessionStatus.SCHEDULED || session.getStatus() == SessionStatus.WAITING) {
            session.setStatus(SessionStatus.IN_PROGRESS);
            if (session.getStartedAt() == null) {
                session.setStartedAt(LocalDateTime.now());
            }
        }
        return toDTO(sessionRepository.save(session));
    }

    @Transactional
    public TelemedicineSessionDTO endSession(Long id) {
        TelemedicineSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        session.setStatus(SessionStatus.COMPLETED);
        session.setEndedAt(LocalDateTime.now());
        return toDTO(sessionRepository.save(session));
    }

    @Transactional
    public TelemedicineSessionDTO updateStatus(Long id, SessionStatus status) {
        TelemedicineSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        session.setStatus(status);
        if (status == SessionStatus.CANCELLED) {
            session.setEndedAt(LocalDateTime.now());
        }
        return toDTO(sessionRepository.save(session));
    }

    private TelemedicineSessionDTO toDTO(TelemedicineSession session) {
        return TelemedicineSessionDTO.builder()
                .id(session.getId())
                .appointmentId(session.getAppointment().getId())
                .doctorId(session.getDoctor().getId())
                .patientProfileId(session.getPatientProfile().getId())
                .doctorName("Dr. " + session.getDoctor().getFullName())
                .patientName(session.getPatientProfile().getFullName())
                .departmentName(session.getDoctor().getDepartment().getName())
                .sessionUrl(session.getSessionUrl())
                .status(session.getStatus())
                .scheduledAt(session.getScheduledAt())
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .notes(session.getNotes())
                .consentGiven(session.getConsentGiven())
                .createdAt(session.getCreatedAt())
                .build();
    }
}
