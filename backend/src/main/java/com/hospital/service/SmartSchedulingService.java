package com.hospital.service;

import com.hospital.dto.ScheduleDTO;
import com.hospital.dto.ScheduleRequest;
import com.hospital.entity.Doctor;
import com.hospital.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Honest Name: Template Schedule Generator
 * Note: Simply generates Mon-Fri 9-17 slots, not an AI scheduler.
 */
@Service
@RequiredArgsConstructor
public class SmartSchedulingService {

    private final DoctorRepository doctorRepository;
    private final ScheduleService scheduleService;

    @Transactional
    public List<ScheduleDTO> autoGenerateNextWeek(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        // Analyze: For MVP, we'll check next week's Monday to Friday and auto-generate
        // 09:00 to 17:00
        LocalDate nextMonday = LocalDate.now().plusDays(8 - LocalDate.now().getDayOfWeek().getValue());

        List<ScheduleDTO> generated = new ArrayList<>();
        int slotDurationMinutes = 30;

        for (int i = 0; i < 5; i++) {
            LocalDate workDate = nextMonday.plusDays(i);
            ScheduleRequest request = new ScheduleRequest();
            request.setDoctorId(doctor.getId());
            request.setWorkDate(workDate);
            request.setStartTime(LocalTime.of(9, 0));
            request.setEndTime(LocalTime.of(17, 0));
            request.setMaxPatients(1); // Assuming 1 patient per 30 mins

            generated.addAll(scheduleService.generateSlots(request, slotDurationMinutes));
        }

        return generated;
    }
}
