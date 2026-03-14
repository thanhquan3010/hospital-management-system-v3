package com.hospital.controller;

import com.hospital.dto.*;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.MedicalRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/medical-records")
@RequiredArgsConstructor
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<MedicalRecordDTO> createRecord(
            @Valid @RequestBody MedicalRecordRequest request,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(medicalRecordService.createRecord(userDetails.getId(), request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.canAccessMedicalRecord(#id)")
    public ResponseEntity<MedicalRecordDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(medicalRecordService.getById(id));
    }

    @GetMapping("/patient/{patientProfileId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('DOCTOR') and @securityService.hasPatientRelationship(#patientProfileId))")
    public ResponseEntity<List<MedicalRecordDTO>> getByPatient(@PathVariable Long patientProfileId) {
        return ResponseEntity.ok(medicalRecordService.getByPatient(patientProfileId));
    }

    @GetMapping("/my-records")
    public ResponseEntity<List<MedicalRecordDTO>> getMyRecords(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(medicalRecordService.getByUserId(userDetails.getId()));
    }

    // Allergy endpoints
    @PostMapping("/allergies")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN') or hasRole('STAFF')")
    public ResponseEntity<AllergyDTO> addAllergy(@Valid @RequestBody AllergyRequest request) {
        return ResponseEntity.ok(medicalRecordService.addAllergy(request));
    }

    @GetMapping("/allergies/patient/{patientProfileId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or (hasRole('DOCTOR') and @securityService.hasPatientRelationship(#patientProfileId)) or @securityService.isOwnProfile(#patientProfileId)")
    public ResponseEntity<List<AllergyDTO>> getAllergies(@PathVariable Long patientProfileId) {
        return ResponseEntity.ok(medicalRecordService.getAllergiesByPatient(patientProfileId));
    }

    @DeleteMapping("/allergies/{id}")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAllergy(@PathVariable Long id) {
        medicalRecordService.deleteAllergy(id);
        return ResponseEntity.ok().build();
    }
}
