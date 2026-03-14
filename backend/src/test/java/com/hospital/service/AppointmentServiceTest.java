package com.hospital.service;

import com.hospital.dto.AppointmentDTO;
import com.hospital.dto.AppointmentRequest;
import com.hospital.entity.*;
import com.hospital.enums.AppointmentStatus;
import com.hospital.enums.SlotStatus;
import com.hospital.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private PatientProfileRepository patientProfileRepository;
    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private AppointmentSlotRepository appointmentSlotRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private AppointmentService appointmentService;

    private PatientProfile patient;
    private Doctor doctor;
    private Department department;
    private AppointmentSlot slot;
    private DoctorSchedule doctorSchedule;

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

        doctorSchedule = new DoctorSchedule();
        doctorSchedule.setId(40L);
        doctorSchedule.setDoctor(doctor);
        doctorSchedule.setWorkDate(LocalDate.now());

        slot = new AppointmentSlot();
        slot.setId(30L);
        slot.setDoctorSchedule(doctorSchedule);
        slot.setStatus(SlotStatus.AVAILABLE);
        slot.setBookedCount(0);
        slot.setQuota(1);
    }

    @Test
    void bookAppointment_Success() {
        AppointmentRequest req = new AppointmentRequest();
        req.setPatientProfileId(10L);
        req.setDoctorId(20L);
        req.setDepartmentId(1L);
        req.setSlotId(30L);
        req.setAppointmentDate(LocalDate.now());

        when(patientProfileRepository.findById(10L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(20L)).thenReturn(Optional.of(doctor));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(appointmentSlotRepository.findById(30L)).thenReturn(Optional.of(slot));

        Appointment savedAppt = Appointment.builder()
                .id(100L)
                .patientProfile(patient)
                .doctor(doctor)
                .department(department)
                .slot(slot)
                .appointmentDate(LocalDate.now())
                .status(AppointmentStatus.PENDING)
                .build();

        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppt);

        AppointmentDTO result = appointmentService.bookAppointment(1L, req);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(SlotStatus.FULL, slot.getStatus());
        verify(appointmentSlotRepository, times(1)).save(slot);
        verify(appointmentRepository, times(1)).save(any(Appointment.class));
        verify(auditLogService, times(1)).logAction(eq("CREATE"), eq("Appointment"), any(), anyString());
        verify(eventPublisher, times(1)).publishEvent(any());
    }

    @Test
    void bookAppointment_Fails_WhenSlotFull() {
        slot.setStatus(SlotStatus.FULL);

        AppointmentRequest req = new AppointmentRequest();
        req.setPatientProfileId(10L);
        req.setDoctorId(20L);
        req.setDepartmentId(1L);
        req.setSlotId(30L);
        req.setAppointmentDate(LocalDate.now());

        when(patientProfileRepository.findById(10L)).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(20L)).thenReturn(Optional.of(doctor));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(appointmentSlotRepository.findById(30L)).thenReturn(Optional.of(slot));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            appointmentService.bookAppointment(1L, req);
        });

        assertEquals("Slot is no longer available", exception.getMessage());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }
}
