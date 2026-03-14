package com.hospital.controller;

import com.hospital.dto.ClinicalAlertDTO;
import com.hospital.service.ClinicalDecisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/clinical")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
public class ClinicalDecisionController {

    private final ClinicalDecisionService clinicalDecisionService;

    @PostMapping("/check-interactions")
    public ResponseEntity<ClinicalAlertDTO.InteractionCheckResult> checkInteractions(
            @RequestParam(required = false) Long patientProfileId,
            @RequestBody List<String> drugNames) {
        return ResponseEntity.ok(clinicalDecisionService.checkInteractions(patientProfileId, drugNames));
    }
}
