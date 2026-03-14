package com.hospital.controller;

import com.hospital.dto.DashboardStatsDTO;
import com.hospital.dto.DepartmentStatsDTO;
import com.hospital.dto.DoctorUtilizationDTO;
import com.hospital.dto.PredictionStatsDTO;
import com.hospital.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        return ResponseEntity.ok(analyticsService.getDashboardStats());
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<DoctorUtilizationDTO>> getDoctorUtilization() {
        return ResponseEntity.ok(analyticsService.getDoctorUtilization());
    }

    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentStatsDTO>> getDepartmentStats() {
        return ResponseEntity.ok(analyticsService.getDepartmentStats());
    }

    @GetMapping("/predictions")
    public ResponseEntity<PredictionStatsDTO> getPredictions() {
        return ResponseEntity.ok(analyticsService.getPredictions());
    }
}
