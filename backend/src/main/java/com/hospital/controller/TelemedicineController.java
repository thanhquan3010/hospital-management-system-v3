package com.hospital.controller;

import com.hospital.dto.TelemedicineSessionDTO;
import com.hospital.dto.TelemedicineSessionRequest;
import com.hospital.enums.SessionStatus;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.TelemedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/telemedicine")
@RequiredArgsConstructor
public class TelemedicineController {

    private final TelemedicineService sessionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR')")
    public ResponseEntity<TelemedicineSessionDTO> createSession(
            @Valid @RequestBody TelemedicineSessionRequest request) {
        return ResponseEntity.ok(sessionService.createSession(request));
    }

    @GetMapping("/my")
    public ResponseEntity<List<TelemedicineSessionDTO>> getMySessions(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(sessionService.getByPatient(userDetails.getId()));
    }

    @GetMapping("/doctor")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<List<TelemedicineSessionDTO>> getDoctorSessions(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(sessionService.getByDoctor(userDetails.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TelemedicineSessionDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.getById(id));
    }

    @PatchMapping("/{id}/join")
    public ResponseEntity<TelemedicineSessionDTO> joinSession(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.joinSession(id));
    }

    @PatchMapping("/{id}/end")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<TelemedicineSessionDTO> endSession(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.endSession(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public ResponseEntity<TelemedicineSessionDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam SessionStatus status) {
        return ResponseEntity.ok(sessionService.updateStatus(id, status));
    }
}
