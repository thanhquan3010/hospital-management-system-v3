package com.hospital.controller;

import com.hospital.dto.PatientProfileDTO;
import com.hospital.dto.PatientProfileRequest;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.PatientProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientProfileController {

    private final PatientProfileService patientProfileService;

    @GetMapping("/me")
    public ResponseEntity<List<PatientProfileDTO>> getMyProfiles(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(patientProfileService.getMyProfiles(userDetails.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.isOwnProfile(#id) or (hasRole('DOCTOR') and @securityService.hasPatientRelationship(#id))")
    public ResponseEntity<PatientProfileDTO> getProfileById(@PathVariable Long id) {
        return ResponseEntity.ok(patientProfileService.getProfileById(id));
    }

    @PostMapping
    public ResponseEntity<PatientProfileDTO> createSelfProfile(
            @Valid @RequestBody PatientProfileRequest request,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(patientProfileService.createSelfProfile(userDetails.getId(), request));
    }

    @PostMapping("/dependents")
    public ResponseEntity<PatientProfileDTO> createDependentProfile(
            @Valid @RequestBody PatientProfileRequest request,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(patientProfileService.createDependentProfile(userDetails.getId(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('STAFF') or @securityService.isOwnProfile(#id)")
    public ResponseEntity<PatientProfileDTO> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody PatientProfileRequest request,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(patientProfileService.updateProfile(id, request, userDetails.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @securityService.isOwnProfile(#id)")
    public ResponseEntity<?> deleteProfile(@PathVariable Long id) {
        patientProfileService.deleteProfile(id);
        return ResponseEntity.ok().build();
    }
}
