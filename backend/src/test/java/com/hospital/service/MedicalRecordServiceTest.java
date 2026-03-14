package com.hospital.service;

import com.hospital.dto.MedicalRecordDTO;
import com.hospital.dto.MedicalRecordRequest;
import com.hospital.entity.*;
import com.hospital.event.MedicalRecordUpdatedEvent;
import com.hospital.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MedicalRecordServiceTest {

    @Mock private MedicalRecordRepository medicalRecordRepository;
    @Mock private AllergyRepository allergyRepository;
    @Mock private PatientProfileRepository patientProfileRepository;
    @Mock private AppointmentRepository appointmentRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private MedicalRecordService medicalRecordService;

    private PatientProfile patient;
    private Doctor doctor;
    private Department department;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(1L);

        patient = new PatientProfile();
        patient.setId(10L);
        patient.setUser(user);
        patient.setFullName("John Doe");

        department = new Department();
        department.setId(1L);
        department.setName("Cardiology");

        doctor = new Doctor();
        doctor.setId(20L);
        doctor.setFullName("Dr. Smith");
        doctor.setDepartment(department);
    }

    @Test
    void createRecord_Success_PublishesEvent() {
        MedicalRecordRequest request = new MedicalRecordRequest();
        request.setPatientProfileId(10L);
        request.setVisitSummary("Annual checkup");
        request.setDiagnosis("Healthy");

        when(patientProfileRepository.findById(10L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(20L)).thenReturn(Optional.of(doctor));
        when(medicalRecordRepository.save(any(MedicalRecord.class))).thenAnswer(inv -> {
            MedicalRecord r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        MedicalRecordDTO result = medicalRecordService.createRecord(20L, request);

        assertNotNull(result);
        assertEquals("John Doe", result.getPatientName());
        verify(eventPublisher).publishEvent(any(MedicalRecordUpdatedEvent.class));
    }

    @Test
    void createRecord_Fails_WhenPatientNotFound() {
        MedicalRecordRequest request = new MedicalRecordRequest();
        request.setPatientProfileId(999L);

        when(patientProfileRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> medicalRecordService.createRecord(20L, request));
    }

    @Test
    void getByPatient_ReturnsList() {
        MedicalRecord record = MedicalRecord.builder()
                .id(1L).patientProfile(patient).doctor(doctor)
                .visitSummary("Visit").diagnosis("OK").build();

        when(medicalRecordRepository.findByPatientProfileIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(record));

        List<MedicalRecordDTO> results = medicalRecordService.getByPatient(10L);
        assertEquals(1, results.size());
        assertEquals("Dr. Smith", results.get(0).getDoctorName());
    }
}
