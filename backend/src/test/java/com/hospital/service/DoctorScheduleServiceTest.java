package com.hospital.service;

import com.hospital.dto.ScheduleDTO;
import com.hospital.entity.Doctor;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.DoctorScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DoctorScheduleServiceTest {

    @Mock
    private DoctorRepository doctorRepository;
    @Mock
    private DoctorScheduleRepository scheduleRepository;

    @InjectMocks
    private SmartSchedulingService smartSchedulingService; // Testing the schedule generator

    @Mock
    private ScheduleService scheduleService; // Mock the underlying single-day generator

    private Doctor doctor;

    @BeforeEach
    void setUp() {
        doctor = new Doctor();
        doctor.setId(1L);
        doctor.setFullName("Dr. Test");
    }

    @Test
    void autoGenerateNextWeek_Success() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

        ScheduleDTO fakeResult = ScheduleDTO.builder().build();
        when(scheduleService.generateSlots(any(), eq(30)))
                .thenReturn(Collections.singletonList(fakeResult));

        List<ScheduleDTO> generated = smartSchedulingService.autoGenerateNextWeek(1L);

        assertNotNull(generated);
        // Expecting 5 days * 1 output item = 5
        assertEquals(5, generated.size());
        verify(scheduleService, times(5)).generateSlots(any(), eq(30));
    }
}
