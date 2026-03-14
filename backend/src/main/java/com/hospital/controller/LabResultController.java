package com.hospital.controller;

import com.hospital.dto.LabResultDTO;
import com.hospital.dto.LabResultRequest;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.LabResultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/lab-results")
@RequiredArgsConstructor
public class LabResultController {

    private final LabResultService labResultService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR') or hasRole('STAFF') or hasRole('ADMIN')")
    public ResponseEntity<LabResultDTO> createLabResult(
            @Valid @RequestBody LabResultRequest request,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(labResultService.createLabResult(userDetails.getId(), request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.canAccessLabResult(#id)")
    public ResponseEntity<LabResultDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(labResultService.getById(id));
    }

    @GetMapping("/patient/{patientProfileId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('DOCTOR') and @securityService.hasPatientRelationship(#patientProfileId))")
    public ResponseEntity<List<LabResultDTO>> getByPatient(@PathVariable Long patientProfileId) {
        return ResponseEntity.ok(labResultService.getByPatient(patientProfileId));
    }

    @GetMapping("/appointment/{appointmentId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.canAccessAppointment(#appointmentId)")
    public ResponseEntity<List<LabResultDTO>> getByAppointment(@PathVariable Long appointmentId) {
        return ResponseEntity.ok(labResultService.getByAppointment(appointmentId));
    }

    @GetMapping("/patient/{patientProfileId}/abnormal")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('DOCTOR') and @securityService.hasPatientRelationship(#patientProfileId))")
    public ResponseEntity<List<LabResultDTO>> getAbnormalByPatient(@PathVariable Long patientProfileId) {
        return ResponseEntity.ok(labResultService.getAbnormalByPatient(patientProfileId));
    }

    @GetMapping("/my")
    public ResponseEntity<List<LabResultDTO>> getMyLabResults(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(labResultService.getByUserId(userDetails.getId()));
    }
}
