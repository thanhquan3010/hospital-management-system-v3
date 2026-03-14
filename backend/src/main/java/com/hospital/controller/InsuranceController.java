package com.hospital.controller;

import com.hospital.dto.InsClaimCreateRequest;
import com.hospital.dto.InsClaimDenialRequest;
import com.hospital.dto.InsEligibilityCheckRequest;
import com.hospital.dto.InsPayerRequest;
import com.hospital.dto.InsPolicyRequest;
import com.hospital.dto.InsPriorAuthorizationRequest;
import com.hospital.dto.InsStatusUpdateRequest;
import com.hospital.dto.InsuranceDashboardDTO;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.InsuranceService;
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
@RequestMapping("/api/insurance")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
public class InsuranceController {

    private final InsuranceService insuranceService;

    @GetMapping("/dashboard")
    public ResponseEntity<InsuranceDashboardDTO> getDashboard() {
        return ResponseEntity.ok(insuranceService.getDashboard());
    }

    @GetMapping("/payers")
    public ResponseEntity<List<Map<String, Object>>> listPayers() {
        return ResponseEntity.ok(insuranceService.listPayers());
    }

    @PostMapping("/payers")
    public ResponseEntity<Map<String, Object>> createPayer(@Valid @RequestBody InsPayerRequest request) {
        return ResponseEntity.ok(insuranceService.createPayer(request));
    }

    @GetMapping("/policies")
    public ResponseEntity<List<Map<String, Object>>> listPolicies() {
        return ResponseEntity.ok(insuranceService.listPolicies());
    }

    @PostMapping("/policies")
    public ResponseEntity<Map<String, Object>> createPolicy(@Valid @RequestBody InsPolicyRequest request) {
        return ResponseEntity.ok(insuranceService.createPolicy(request));
    }

    @GetMapping("/eligibility-checks")
    public ResponseEntity<List<Map<String, Object>>> listEligibilityChecks() {
        return ResponseEntity.ok(insuranceService.listEligibilityChecks());
    }

    @PostMapping("/eligibility-checks")
    public ResponseEntity<Map<String, Object>> createEligibilityCheck(@Valid @RequestBody InsEligibilityCheckRequest request,
                                                                      Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(insuranceService.createEligibilityCheck(userDetails.getId(), userDetails.getUsername(), request));
    }

    @GetMapping("/prior-authorizations")
    public ResponseEntity<List<Map<String, Object>>> listPriorAuthorizations() {
        return ResponseEntity.ok(insuranceService.listPriorAuthorizations());
    }

    @PostMapping("/prior-authorizations")
    public ResponseEntity<Map<String, Object>> createPriorAuthorization(@Valid @RequestBody InsPriorAuthorizationRequest request,
                                                                        Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(insuranceService.createPriorAuthorization(userDetails.getId(), userDetails.getUsername(), request));
    }

    @PatchMapping("/prior-authorizations/{id}/status")
    public ResponseEntity<Map<String, Object>> updatePriorAuthorizationStatus(@PathVariable Long id,
                                                                              @RequestBody InsStatusUpdateRequest request,
                                                                              Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(insuranceService.updatePriorAuthorizationStatus(id, userDetails.getId(), userDetails.getUsername(), request));
    }

    @GetMapping("/claims")
    public ResponseEntity<List<Map<String, Object>>> listClaims() {
        return ResponseEntity.ok(insuranceService.listClaims());
    }

    @PostMapping("/claims")
    public ResponseEntity<Map<String, Object>> createClaim(@Valid @RequestBody InsClaimCreateRequest request,
                                                           Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(insuranceService.createClaim(userDetails.getId(), userDetails.getUsername(), request));
    }

    @PatchMapping("/claims/{id}/submit")
    public ResponseEntity<Map<String, Object>> submitClaim(@PathVariable Long id, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(insuranceService.submitClaim(id, userDetails.getUsername()));
    }

    @GetMapping("/denials")
    public ResponseEntity<List<Map<String, Object>>> listDenials() {
        return ResponseEntity.ok(insuranceService.listDenials());
    }

    @PostMapping("/claims/{claimId}/denials")
    public ResponseEntity<Map<String, Object>> createDenial(@PathVariable Long claimId,
                                                            @Valid @RequestBody InsClaimDenialRequest request,
                                                            Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(insuranceService.createDenial(claimId, userDetails.getId(), userDetails.getUsername(), request));
    }

    @PatchMapping("/denials/{id}/status")
    public ResponseEntity<Map<String, Object>> updateDenialStatus(@PathVariable Long id,
                                                                  @RequestBody InsStatusUpdateRequest request,
                                                                  Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(insuranceService.updateDenialStatus(id, userDetails.getUsername(), request));
    }
}
