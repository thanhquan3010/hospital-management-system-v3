package com.hospital.controller;

import com.hospital.dto.SymptomCheckDTO;
import com.hospital.dto.SymptomCheckRequest;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.SymptomCheckerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/symptom-checker")
@RequiredArgsConstructor
public class SymptomCheckerController {

    private final SymptomCheckerService checkerService;

    @PostMapping("/analyze")
    public ResponseEntity<SymptomCheckDTO> analyzeSymptoms(
            @Valid @RequestBody SymptomCheckRequest request,
            Authentication authentication) {
        Long userId = null;
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl) {
            userId = ((UserDetailsImpl) authentication.getPrincipal()).getId();
        }
        return ResponseEntity.ok(checkerService.analyzeSymptoms(request, userId));
    }

    @GetMapping("/history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SymptomCheckDTO>> getHistory(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(checkerService.getHistory(userDetails.getId()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<SymptomCheckDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(checkerService.getById(id));
    }
}
