package com.hospital.service;

import com.hospital.dto.LabResultDTO;
import com.hospital.dto.LabResultRequest;
import com.hospital.entity.*;
import com.hospital.enums.LabCategory;
import com.hospital.event.LabResultAbnormalEvent;
import com.hospital.event.LabResultCreatedEvent;
import com.hospital.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LabResultServiceTest {

    @Mock private LabResultRepository labResultRepository;
    @Mock private PatientProfileRepository patientProfileRepository;
    @Mock private AppointmentRepository appointmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private LabResultService labResultService;

    private PatientProfile patient;
    private User uploadedBy;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(1L);

        patient = new PatientProfile();
        patient.setId(10L);
        patient.setUser(user);
        patient.setFullName("John Doe");

        uploadedBy = new User();
        uploadedBy.setId(2L);
        uploadedBy.setEmail("lab@hospital.com");
    }

    @Test
    void createLabResult_Normal_PublishesCreatedEvent() {
        LabResultRequest request = new LabResultRequest();
        request.setPatientProfileId(10L);
        request.setTestName("Blood Sugar");
        request.setTestCategory(LabCategory.BLOOD);
        request.setResult("90");
        request.setUnit("mg/dL");
        request.setReferenceRange("70-100");
        request.setIsAbnormal(false);

        when(patientProfileRepository.findById(10L)).thenReturn(Optional.of(patient));
        when(userRepository.findById(2L)).thenReturn(Optional.of(uploadedBy));
        when(labResultRepository.save(any(LabResult.class))).thenAnswer(inv -> {
            LabResult r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        LabResultDTO result = labResultService.createLabResult(2L, request);

        assertNotNull(result);
        assertEquals("Blood Sugar", result.getTestName());
        verify(eventPublisher).publishEvent(any(LabResultCreatedEvent.class));
        verify(eventPublisher, never()).publishEvent(any(LabResultAbnormalEvent.class));
    }

    @Test
    void createLabResult_Abnormal_PublishesBothEvents() {
        LabResultRequest request = new LabResultRequest();
        request.setPatientProfileId(10L);
        request.setTestName("Blood Sugar");
        request.setTestCategory(LabCategory.BLOOD);
        request.setResult("250");
        request.setUnit("mg/dL");
        request.setReferenceRange("70-100");
        request.setIsAbnormal(true);

        when(patientProfileRepository.findById(10L)).thenReturn(Optional.of(patient));
        when(userRepository.findById(2L)).thenReturn(Optional.of(uploadedBy));
        when(labResultRepository.save(any(LabResult.class))).thenAnswer(inv -> {
            LabResult r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        LabResultDTO result = labResultService.createLabResult(2L, request);

        assertNotNull(result);
        assertTrue(result.getIsAbnormal());
        verify(eventPublisher).publishEvent(any(LabResultCreatedEvent.class));
        verify(eventPublisher).publishEvent(any(LabResultAbnormalEvent.class));
    }

    @Test
    void createLabResult_Fails_WhenPatientNotFound() {
        LabResultRequest request = new LabResultRequest();
        request.setPatientProfileId(999L);

        when(patientProfileRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> labResultService.createLabResult(2L, request));
    }
}
