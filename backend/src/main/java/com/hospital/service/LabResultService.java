package com.hospital.service;

import com.hospital.dto.LabResultDTO;
import com.hospital.dto.LabResultRequest;
import com.hospital.entity.*;
import com.hospital.repository.*;
import com.hospital.event.LabResultCreatedEvent;
import com.hospital.event.LabResultAbnormalEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LabResultService {

        private final LabResultRepository labResultRepository;
        private final PatientProfileRepository patientProfileRepository;
        private final AppointmentRepository appointmentRepository;
        private final UserRepository userRepository;
        private final ApplicationEventPublisher eventPublisher;

        @Transactional
        public LabResultDTO createLabResult(Long uploadedByUserId, LabResultRequest request) {
                PatientProfile patient = patientProfileRepository.findById(request.getPatientProfileId())
                                .orElseThrow(() -> new RuntimeException("Patient not found"));
                User uploadedBy = userRepository.findById(uploadedByUserId)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                LabResult labResult = LabResult.builder()
                                .patientProfile(patient)
                                .testName(request.getTestName())
                                .testCategory(request.getTestCategory())
                                .result(request.getResult())
                                .unit(request.getUnit())
                                .referenceRange(request.getReferenceRange())
                                .isAbnormal(request.getIsAbnormal() != null ? request.getIsAbnormal() : false)
                                .notes(request.getNotes())
                                .uploadedBy(uploadedBy)
                                .build();

                if (request.getAppointmentId() != null) {
                        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                                        .orElseThrow(() -> new RuntimeException("Appointment not found"));
                        labResult.setAppointment(appointment);
                }

                LabResult saved = labResultRepository.save(labResult);

                eventPublisher.publishEvent(new LabResultCreatedEvent(
                                this,
                                saved.getId(),
                                saved.getPatientProfile().getUser().getId(),
                                saved.getTestName()));

                // Publish abnormal result event for follow-up triggers
                if (Boolean.TRUE.equals(saved.getIsAbnormal())) {
                        Long doctorId = saved.getAppointment() != null
                                        ? saved.getAppointment().getDoctor().getId()
                                        : null;
                        eventPublisher.publishEvent(new LabResultAbnormalEvent(
                                        this,
                                        saved.getId(),
                                        saved.getPatientProfile().getUser().getId(),
                                        doctorId,
                                        saved.getTestName(),
                                        "ABNORMAL"));
                }

                return toDTO(saved);
        }

        public List<LabResultDTO> getByPatient(Long patientProfileId) {
                return labResultRepository.findByPatientProfileIdOrderByCreatedAtDesc(patientProfileId)
                                .stream().map(this::toDTO).collect(Collectors.toList());
        }

        public List<LabResultDTO> getByUserId(Long userId) {
                return labResultRepository.findByPatientProfileUserIdOrderByCreatedAtDesc(userId)
                                .stream().map(this::toDTO).collect(Collectors.toList());
        }

        public List<LabResultDTO> getByAppointment(Long appointmentId) {
                return labResultRepository.findByAppointmentId(appointmentId)
                                .stream().map(this::toDTO).collect(Collectors.toList());
        }

        public List<LabResultDTO> getAbnormalByPatient(Long patientProfileId) {
                return labResultRepository.findByPatientProfileIdAndIsAbnormalTrue(patientProfileId)
                                .stream().map(this::toDTO).collect(Collectors.toList());
        }

        public LabResultDTO getById(Long id) {
                return toDTO(labResultRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Lab result not found")));
        }

        private LabResultDTO toDTO(LabResult l) {
                return LabResultDTO.builder()
                                .id(l.getId())
                                .patientProfileId(l.getPatientProfile().getId())
                                .patientName(l.getPatientProfile().getFullName())
                                .appointmentId(l.getAppointment() != null ? l.getAppointment().getId() : null)
                                .testName(l.getTestName())
                                .testCategory(l.getTestCategory())
                                .result(l.getResult())
                                .unit(l.getUnit())
                                .referenceRange(l.getReferenceRange())
                                .isAbnormal(l.getIsAbnormal())
                                .notes(l.getNotes())
                                .uploadedByName(l.getUploadedBy() != null ? l.getUploadedBy().getEmail() : null)
                                .createdAt(l.getCreatedAt())
                                .build();
        }
}
