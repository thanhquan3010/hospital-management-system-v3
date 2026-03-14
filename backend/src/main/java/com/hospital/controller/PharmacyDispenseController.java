package com.hospital.controller;

import com.hospital.dto.PharmacyDashboardDTO;
import com.hospital.dto.PharmacyDispenseDTO;
import com.hospital.dto.PharmacyDispenseStatusUpdateRequest;
import com.hospital.enums.RxDispenseStatus;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.PharmacyDispenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/pharmacy")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
public class PharmacyDispenseController {

    private final PharmacyDispenseService pharmacyDispenseService;

    @GetMapping("/dashboard")
    public ResponseEntity<PharmacyDashboardDTO> getDashboardStats() {
        return ResponseEntity.ok(pharmacyDispenseService.getDashboardStats());
    }

    @GetMapping("/dispenses")
    public ResponseEntity<List<PharmacyDispenseDTO>> getDispenses(
            @RequestParam(required = false) RxDispenseStatus status) {
        return ResponseEntity.ok(pharmacyDispenseService.getDispenses(status));
    }

    @GetMapping("/dispenses/{id}")
    public ResponseEntity<PharmacyDispenseDTO> getDispenseById(@PathVariable Long id) {
        return ResponseEntity.ok(pharmacyDispenseService.getDispenseById(id));
    }

    @PatchMapping("/dispenses/{id}/status")
    public ResponseEntity<PharmacyDispenseDTO> updateStatus(@PathVariable Long id,
                                                            @Valid @RequestBody PharmacyDispenseStatusUpdateRequest request,
                                                            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(pharmacyDispenseService.updateStatus(
                id,
                userDetails.getId(),
                userDetails.getUsername(),
                request));
    }
}
