package com.hospital.controller;

import com.hospital.dto.HealthContentDTO;
import com.hospital.dto.HealthContentRequest;
import com.hospital.enums.ContentCategory;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.HealthContentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/health-content")
@RequiredArgsConstructor
public class HealthContentController {

    private final HealthContentService contentService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('DOCTOR')")
    public ResponseEntity<HealthContentDTO> createContent(
            @Valid @RequestBody HealthContentRequest request,
            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(contentService.createContent(request, userDetails.getId()));
    }

    @GetMapping
    public ResponseEntity<List<HealthContentDTO>> getAllPublished() {
        return ResponseEntity.ok(contentService.getAllPublished());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealthContentDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(contentService.getById(id));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<HealthContentDTO>> getByCategory(@PathVariable ContentCategory category) {
        return ResponseEntity.ok(contentService.getByCategory(category));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<HealthContentDTO>> getByDepartment(@PathVariable Long departmentId) {
        return ResponseEntity.ok(contentService.getByDepartment(departmentId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<HealthContentDTO>> search(@RequestParam String q) {
        return ResponseEntity.ok(contentService.search(q));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HealthContentDTO> publishContent(
            @PathVariable Long id,
            @RequestParam Boolean isPublished) {
        return ResponseEntity.ok(contentService.updatePublishStatus(id, isPublished));
    }
}
