package com.hospital.controller;

import com.hospital.dto.PharmacyInventoryAdjustmentRequest;
import com.hospital.dto.PharmacyInventoryBatchDTO;
import com.hospital.dto.PharmacyInventoryBatchRequest;
import com.hospital.dto.PharmacyInventoryOverviewDTO;
import com.hospital.dto.PharmacyInventoryTransferRequest;
import com.hospital.dto.PharmacyStockMovementDTO;
import com.hospital.enums.RxStockMovementType;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.PharmacyInventoryService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/pharmacy/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
public class PharmacyInventoryController {

    private final PharmacyInventoryService pharmacyInventoryService;

    @GetMapping("/overview")
    public ResponseEntity<PharmacyInventoryOverviewDTO> getOverview() {
        return ResponseEntity.ok(pharmacyInventoryService.getOverview());
    }

    @GetMapping("/batches")
    public ResponseEntity<List<PharmacyInventoryBatchDTO>> getBatches() {
        return ResponseEntity.ok(pharmacyInventoryService.getBatches());
    }

    @PostMapping("/batches")
    public ResponseEntity<PharmacyInventoryBatchDTO> createBatch(@Valid @RequestBody PharmacyInventoryBatchRequest request,
                                                                 Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(pharmacyInventoryService.createBatch(
                userDetails.getId(),
                userDetails.getUsername(),
                request));
    }

    @PatchMapping("/batches/{id}/adjust")
    public ResponseEntity<PharmacyInventoryBatchDTO> adjustBatch(@PathVariable Long id,
                                                                 @RequestBody PharmacyInventoryAdjustmentRequest request,
                                                                 Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(pharmacyInventoryService.adjustBatch(
                id,
                userDetails.getId(),
                userDetails.getUsername(),
                request));
    }

    @PatchMapping("/batches/{id}/transfer")
    public ResponseEntity<PharmacyInventoryBatchDTO> transferBatch(@PathVariable Long id,
                                                                   @Valid @RequestBody PharmacyInventoryTransferRequest request,
                                                                   Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(pharmacyInventoryService.transferBatch(
                id,
                userDetails.getId(),
                userDetails.getUsername(),
                request));
    }

    @GetMapping("/movements")
    public ResponseEntity<List<PharmacyStockMovementDTO>> getRecentMovements(
            @RequestParam(required = false) RxStockMovementType movementType) {
        return ResponseEntity.ok(pharmacyInventoryService.getRecentMovements(movementType));
    }
}
