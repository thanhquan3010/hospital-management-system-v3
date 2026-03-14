package com.hospital.controller;

import com.hospital.dto.HrCredentialRequest;
import com.hospital.dto.HrDashboardDTO;
import com.hospital.dto.HrLeaveRequestCreateRequest;
import com.hospital.dto.HrLeaveStatusUpdateRequest;
import com.hospital.dto.HrShiftAssignmentRequest;
import com.hospital.dto.HrShiftStatusUpdateRequest;
import com.hospital.dto.HrShiftTemplateRequest;
import com.hospital.dto.HrStaffProfileRequest;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.HrService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/hr")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
public class HrController {

    private final HrService hrService;

    @GetMapping("/dashboard")
    public ResponseEntity<HrDashboardDTO> getDashboard() {
        return ResponseEntity.ok(hrService.getDashboard());
    }

    @GetMapping("/staff")
    public ResponseEntity<List<Map<String, Object>>> listStaff() {
        return ResponseEntity.ok(hrService.listStaffProfiles());
    }

    @PostMapping("/staff")
    public ResponseEntity<Map<String, Object>> createStaff(@Valid @RequestBody HrStaffProfileRequest request) {
        return ResponseEntity.ok(hrService.createStaffProfile(request));
    }

    @GetMapping("/credentials")
    public ResponseEntity<List<Map<String, Object>>> listCredentials() {
        return ResponseEntity.ok(hrService.listCredentials());
    }

    @PostMapping("/credentials")
    public ResponseEntity<Map<String, Object>> createCredential(@Valid @RequestBody HrCredentialRequest request) {
        return ResponseEntity.ok(hrService.createCredential(request));
    }

    @GetMapping("/shift-templates")
    public ResponseEntity<List<Map<String, Object>>> listShiftTemplates() {
        return ResponseEntity.ok(hrService.listShiftTemplates());
    }

    @PostMapping("/shift-templates")
    public ResponseEntity<Map<String, Object>> createShiftTemplate(@Valid @RequestBody HrShiftTemplateRequest request) {
        return ResponseEntity.ok(hrService.createShiftTemplate(request));
    }

    @GetMapping("/shift-assignments")
    public ResponseEntity<List<Map<String, Object>>> listShiftAssignments() {
        return ResponseEntity.ok(hrService.listShiftAssignments());
    }

    @PostMapping("/shift-assignments")
    public ResponseEntity<Map<String, Object>> createShiftAssignment(@Valid @RequestBody HrShiftAssignmentRequest request,
                                                                     Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(hrService.createShiftAssignment(userDetails.getId(), request));
    }

    @PatchMapping("/shift-assignments/{id}/status")
    public ResponseEntity<Map<String, Object>> updateShiftAssignmentStatus(@PathVariable Long id,
                                                                           @RequestBody HrShiftStatusUpdateRequest request,
                                                                           Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(hrService.updateShiftAssignmentStatus(id, userDetails.getUsername(), request));
    }

    @GetMapping("/leave-requests")
    public ResponseEntity<List<Map<String, Object>>> listLeaveRequests() {
        return ResponseEntity.ok(hrService.listLeaveRequests());
    }

    @PostMapping("/leave-requests")
    public ResponseEntity<Map<String, Object>> createLeaveRequest(@Valid @RequestBody HrLeaveRequestCreateRequest request) {
        return ResponseEntity.ok(hrService.createLeaveRequest(request));
    }

    @PatchMapping("/leave-requests/{id}/status")
    public ResponseEntity<Map<String, Object>> updateLeaveRequestStatus(@PathVariable Long id,
                                                                        @RequestBody HrLeaveStatusUpdateRequest request,
                                                                        Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(hrService.updateLeaveRequestStatus(id, userDetails.getId(), userDetails.getUsername(), request));
    }
}
