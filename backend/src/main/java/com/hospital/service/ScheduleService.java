package com.hospital.service;

import com.hospital.dto.ScheduleDTO;
import com.hospital.dto.ScheduleRequest;
import com.hospital.dto.SlotDTO;
import com.hospital.entity.AppointmentSlot;
import com.hospital.entity.Doctor;
import com.hospital.entity.DoctorSchedule;
import com.hospital.enums.SlotStatus;
import com.hospital.repository.AppointmentSlotRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.DoctorScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleService {
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final AppointmentSlotRepository appointmentSlotRepository;
    private final DoctorRepository doctorRepository;

    public List<ScheduleDTO> getDoctorSchedules(Long doctorId, LocalDate fromDate) {
        if (fromDate == null)
            fromDate = LocalDate.now();
        return doctorScheduleRepository.findByDoctorIdAndWorkDateGreaterThanEqualOrderByWorkDateAsc(doctorId, fromDate)
                .stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<SlotDTO> getAvailableSlots(Long doctorId, LocalDate date) {
        return appointmentSlotRepository.findByDoctorScheduleDoctorIdAndDoctorScheduleWorkDate(doctorId, date)
                .stream()
                .filter(slot -> slot.getStatus() == SlotStatus.AVAILABLE)
                .map(this::mapToSlotDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<ScheduleDTO> generateSlots(ScheduleRequest request, int slotDurationMinutes) {
        Doctor doctor = doctorRepository.findById(request.getDoctorId()).orElseThrow();

        // Handle existing
        DoctorSchedule schedule = doctorScheduleRepository
                .findByDoctorIdAndWorkDate(doctor.getId(), request.getWorkDate())
                .orElse(DoctorSchedule.builder()
                        .doctor(doctor)
                        .workDate(request.getWorkDate())
                        .build());

        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        schedule.setMaxPatients(request.getMaxPatients() != null ? request.getMaxPatients() : 20);

        schedule = doctorScheduleRepository.save(schedule);

        // Delete old slots if regenerating
        List<AppointmentSlot> existingSlots = appointmentSlotRepository.findByDoctorScheduleId(schedule.getId());
        if (!existingSlots.isEmpty()) {
            appointmentSlotRepository.deleteAll(existingSlots);
        }

        // Generate new slots
        LocalTime currentTime = request.getStartTime();
        List<AppointmentSlot> slots = new ArrayList<>();

        while (currentTime.plusMinutes(slotDurationMinutes).isBefore(request.getEndTime()) ||
                currentTime.plusMinutes(slotDurationMinutes).equals(request.getEndTime())) {

            AppointmentSlot slot = AppointmentSlot.builder()
                    .doctorSchedule(schedule)
                    .slotStart(currentTime)
                    .slotEnd(currentTime.plusMinutes(slotDurationMinutes))
                    .quota(1) // 1 patient per slot
                    .status(SlotStatus.AVAILABLE)
                    .build();
            slots.add(slot);
            currentTime = currentTime.plusMinutes(slotDurationMinutes);
        }

        appointmentSlotRepository.saveAll(slots);
        return getDoctorSchedules(doctor.getId(), request.getWorkDate());
    }

    private ScheduleDTO mapToDTO(DoctorSchedule schedule) {
        return ScheduleDTO.builder()
                .id(schedule.getId())
                .doctorId(schedule.getDoctor().getId())
                .workDate(schedule.getWorkDate())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .maxPatients(schedule.getMaxPatients())
                .isActive(schedule.getIsActive())
                .build();
    }

    private SlotDTO mapToSlotDTO(AppointmentSlot slot) {
        return SlotDTO.builder()
                .id(slot.getId())
                .scheduleId(slot.getDoctorSchedule().getId())
                .slotStart(slot.getSlotStart())
                .slotEnd(slot.getSlotEnd())
                .quota(slot.getQuota())
                .bookedCount(slot.getBookedCount())
                .status(slot.getStatus())
                .build();
    }
}
