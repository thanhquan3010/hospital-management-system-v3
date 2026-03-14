package com.hospital.service;

import com.hospital.dto.PrescriptionDTO;
import com.hospital.dto.PrescriptionRequest;
import com.hospital.entity.*;
import com.hospital.enums.AppointmentStatus;
import com.hospital.event.PrescriptionCreatedEvent;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ConflictException;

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
public class PrescriptionServiceTest {

    @Mock private PrescriptionRepository prescriptionRepository;
    @Mock private AppointmentRepository appointmentRepository;
    @Mock private DoctorRepository doctorRepository;
    @Mock private MedicationRepository medicationRepository;
    @Mock private RxDispenseRepository rxDispenseRepository;
    @Mock private EmailService emailService;
    @Mock private AuditLogService auditLogService;
    @Mock private ApplicationEventPublisher eventPublisher;

    @InjectMocks private PrescriptionService prescriptionService;

    private Doctor doctor;
    private Appointment appointment;
    private PatientProfile patient;
    private Medication medication;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(1L);

        patient = new PatientProfile();
        patient.setId(10L);
        patient.setUser(user);
        patient.setFullName("John Doe");

        Department department = new Department();
        department.setId(1L);
        department.setName("Cardiology");

        doctor = new Doctor();
        doctor.setId(20L);
        doctor.setFullName("Dr. Smith");
        doctor.setDepartment(department);

        appointment = Appointment.builder()
                .id(100L).patientProfile(patient).doctor(doctor)
                .department(department).status(AppointmentStatus.PENDING).build();

        medication = Medication.builder().id(1L).name("Paracetamol").build();
    }

    @Test
    void createPrescription_Success() {
        PrescriptionRequest.PrescriptionItemRequest itemReq = new PrescriptionRequest.PrescriptionItemRequest();
        itemReq.setMedicationId(1L);
        itemReq.setDosage("500mg");
        itemReq.setFrequency("3x daily");
        itemReq.setDurationDays(7);

        PrescriptionRequest request = new PrescriptionRequest();
        request.setAppointmentId(100L);
        request.setDiagnosis("Headache");
        request.setItems(List.of(itemReq));

        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(appointment));
        when(prescriptionRepository.findByAppointmentId(100L)).thenReturn(Optional.empty());
        when(medicationRepository.findById(1L)).thenReturn(Optional.of(medication));
        when(prescriptionRepository.save(any(Prescription.class))).thenAnswer(inv -> {
            Prescription p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });
        when(rxDispenseRepository.findByPrescriptionId(anyLong())).thenReturn(Optional.empty());

        PrescriptionDTO result = prescriptionService.createPrescription(1L, request);

        assertNotNull(result);
        assertEquals("Headache", result.getDiagnosis());
        assertEquals(AppointmentStatus.COMPLETED, appointment.getStatus());
        verify(eventPublisher).publishEvent(any(PrescriptionCreatedEvent.class));
    }

    @Test
    void createPrescription_Fails_WhenNotDoctorsAppointment() {
        Doctor otherDoctor = new Doctor();
        otherDoctor.setId(99L);

        Appointment otherAppt = Appointment.builder()
                .id(100L).doctor(otherDoctor).build();

        PrescriptionRequest request = new PrescriptionRequest();
        request.setAppointmentId(100L);

        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(otherAppt));

        assertThrows(BadRequestException.class, () -> prescriptionService.createPrescription(1L, request));
    }

    @Test
    void createPrescription_Fails_WhenDuplicate() {
        PrescriptionRequest request = new PrescriptionRequest();
        request.setAppointmentId(100L);

        when(doctorRepository.findByUserId(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findById(100L)).thenReturn(Optional.of(appointment));
        when(prescriptionRepository.findByAppointmentId(100L))
                .thenReturn(Optional.of(new Prescription()));

        assertThrows(ConflictException.class, () -> prescriptionService.createPrescription(1L, request));
    }
}
