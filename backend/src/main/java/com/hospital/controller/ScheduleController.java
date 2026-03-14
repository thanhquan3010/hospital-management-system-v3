package com.hospital.controller;

import com.hospital.dto.ScheduleDTO;
import com.hospital.dto.ScheduleRequest;
import com.hospital.dto.SlotDTO;
import com.hospital.service.ScheduleService;
import com.hospital.service.SmartSchedulingService;
import com.hospital.service.AutoRescheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final SmartSchedulingService smartSchedulingService;
    private final AutoRescheduleService autoRescheduleService;

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<ScheduleDTO>> getDoctorSchedules(
            @PathVariable Long doctorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate) {
        return ResponseEntity.ok(scheduleService.getDoctorSchedules(doctorId, fromDate));
    }

    @GetMapping("/slots")
    public ResponseEntity<List<SlotDTO>> getAvailableSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(scheduleService.getAvailableSlots(doctorId, date));
    }

    @PostMapping("/generate-slots")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<ScheduleDTO>> generateSlots(
            @Valid @RequestBody ScheduleRequest request,
            @RequestParam(defaultValue = "30") int slotDurationMinutes) {
        return ResponseEntity.ok(scheduleService.generateSlots(request, slotDurationMinutes));
    }

    @PostMapping("/doctor/{doctorId}/auto-generate")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<List<ScheduleDTO>> autoGenerateNextWeek(@PathVariable Long doctorId) {
        return ResponseEntity.ok(smartSchedulingService.autoGenerateNextWeek(doctorId));
    }

    @PostMapping("/doctor/{doctorId}/mass-cancel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<Void> massCancel(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        autoRescheduleService.massCancelAndReschedule(doctorId, date);
        return ResponseEntity.noContent().build();
    }
}
