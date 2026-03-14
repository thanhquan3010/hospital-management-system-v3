package com.hospital.controller;

import com.hospital.dto.ReferenceDocumentLinkDTO;
import com.hospital.dto.ReferenceDocumentLinkRequest;
import com.hospital.dto.ReferenceOptionDTO;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.ReferenceDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/reference")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
public class ReferenceDataController {

    private final ReferenceDataService referenceDataService;

    @GetMapping("/patients")
    public ResponseEntity<List<ReferenceOptionDTO>> listPatients() {
        return ResponseEntity.ok(referenceDataService.listPatients());
    }

    @GetMapping("/invoices")
    public ResponseEntity<List<ReferenceOptionDTO>> listInvoices() {
        return ResponseEntity.ok(referenceDataService.listInvoices());
    }

    @GetMapping("/facilities")
    public ResponseEntity<List<ReferenceOptionDTO>> listFacilities() {
        return ResponseEntity.ok(referenceDataService.listFacilities());
    }

    @GetMapping("/departments")
    public ResponseEntity<List<ReferenceOptionDTO>> listDepartments() {
        return ResponseEntity.ok(referenceDataService.listDepartments());
    }

    @GetMapping("/medications")
    public ResponseEntity<List<ReferenceOptionDTO>> listMedications() {
        return ResponseEntity.ok(referenceDataService.listMedications());
    }

    @GetMapping("/payers")
    public ResponseEntity<List<ReferenceOptionDTO>> listPayers() {
        return ResponseEntity.ok(referenceDataService.listPayers());
    }

    @GetMapping("/vendors")
    public ResponseEntity<List<ReferenceOptionDTO>> listVendors() {
        return ResponseEntity.ok(referenceDataService.listVendors());
    }

    @GetMapping("/staff")
    public ResponseEntity<List<ReferenceOptionDTO>> listStaff() {
        return ResponseEntity.ok(referenceDataService.listStaff());
    }

    @GetMapping("/attachments")
    public ResponseEntity<List<ReferenceDocumentLinkDTO>> listDocumentLinks(@RequestParam String domainType,
                                                                            @RequestParam Long domainEntityId) {
        return ResponseEntity.ok(referenceDataService.listDocumentLinks(domainType, domainEntityId));
    }

    @PostMapping("/attachments")
    public ResponseEntity<ReferenceDocumentLinkDTO> createDocumentLink(@Valid @RequestBody ReferenceDocumentLinkRequest request,
                                                                       Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(referenceDataService.createDocumentLink(userDetails.getId(), userDetails.getUsername(), request));
    }
}
