package com.hospital.service;

import com.hospital.dto.AllergyDTO;
import com.hospital.dto.AllergyRequest;
import com.hospital.dto.MedicalRecordDTO;
import com.hospital.dto.MedicalRecordRequest;
import com.hospital.entity.*;
import com.hospital.repository.*;
import com.hospital.event.MedicalRecordUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final AllergyRepository allergyRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public MedicalRecordDTO createRecord(Long doctorId, MedicalRecordRequest request) {
        PatientProfile patient = patientProfileRepository.findById(request.getPatientProfileId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        MedicalRecord record = MedicalRecord.builder()
                .patientProfile(patient)
                .doctor(doctor)
                .visitSummary(request.getVisitSummary())
                .diagnosis(request.getDiagnosis())
                .vitals(request.getVitals())
                .notes(request.getNotes())
                .build();

        if (request.getAppointmentId() != null) {
            Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                    .orElseThrow(() -> new RuntimeException("Appointment not found"));
            record.setAppointment(appointment);
        }

        MedicalRecord saved = medicalRecordRepository.save(record);

        eventPublisher.publishEvent(new MedicalRecordUpdatedEvent(
                this,
                saved.getId(),
                saved.getPatientProfile().getId(),
                saved.getPatientProfile().getUser().getId(),
                saved.getDoctor().getId(),
                saved.getDiagnosis()));

        return toDTO(saved);
    }

    public List<MedicalRecordDTO> getByPatient(Long patientProfileId) {
        return medicalRecordRepository.findByPatientProfileIdOrderByCreatedAtDesc(patientProfileId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<MedicalRecordDTO> getByUserId(Long userId) {
        return medicalRecordRepository.findByPatientProfileUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<MedicalRecordDTO> getByDoctor(Long doctorId) {
        return medicalRecordRepository.findByDoctorIdOrderByCreatedAtDesc(doctorId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public MedicalRecordDTO getById(Long id) {
        return toDTO(medicalRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medical record not found")));
    }

    // Allergy methods
    @Transactional
    public AllergyDTO addAllergy(AllergyRequest request) {
        PatientProfile patient = patientProfileRepository.findById(request.getPatientProfileId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        Allergy allergy = Allergy.builder()
                .patientProfile(patient)
                .allergen(request.getAllergen())
                .severity(request.getSeverity())
                .notes(request.getNotes())
                .build();

        return toAllergyDTO(allergyRepository.save(allergy));
    }

    public List<AllergyDTO> getAllergiesByPatient(Long patientProfileId) {
        return allergyRepository.findByPatientProfileId(patientProfileId)
                .stream().map(this::toAllergyDTO).collect(Collectors.toList());
    }

    @Transactional
    public void deleteAllergy(Long allergyId) {
        allergyRepository.deleteById(allergyId);
    }

    private MedicalRecordDTO toDTO(MedicalRecord r) {
        return MedicalRecordDTO.builder()
                .id(r.getId())
                .patientProfileId(r.getPatientProfile().getId())
                .patientName(r.getPatientProfile().getFullName())
                .appointmentId(r.getAppointment() != null ? r.getAppointment().getId() : null)
                .doctorId(r.getDoctor().getId())
                .doctorName(r.getDoctor().getFullName())
                .departmentName(r.getDoctor().getDepartment().getName())
                .visitSummary(r.getVisitSummary())
                .diagnosis(r.getDiagnosis())
                .vitals(r.getVitals())
                .notes(r.getNotes())
                .createdAt(r.getCreatedAt())
                .build();
    }

    private AllergyDTO toAllergyDTO(Allergy a) {
        return AllergyDTO.builder()
                .id(a.getId())
                .patientProfileId(a.getPatientProfile().getId())
                .allergen(a.getAllergen())
                .severity(a.getSeverity())
                .notes(a.getNotes())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
