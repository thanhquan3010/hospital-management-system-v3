package com.hospital.controller;

import com.hospital.dto.InvAssetRequest;
import com.hospital.dto.InvCategoryRequest;
import com.hospital.dto.InvItemRequest;
import com.hospital.dto.InvMaintenanceRequest;
import com.hospital.dto.InvPurchaseOrderReceiveRequest;
import com.hospital.dto.InvPurchaseOrderRequest;
import com.hospital.dto.InvRequisitionRequest;
import com.hospital.dto.InvRequisitionReviewRequest;
import com.hospital.dto.InvStockLotRequest;
import com.hospital.dto.InvVendorRequest;
import com.hospital.dto.InventoryDashboardDTO;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.InventoryService;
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
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('STAFF')")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/dashboard")
    public ResponseEntity<InventoryDashboardDTO> getDashboard() {
        return ResponseEntity.ok(inventoryService.getDashboard());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Map<String, Object>>> listCategories() {
        return ResponseEntity.ok(inventoryService.listCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<Map<String, Object>> createCategory(@Valid @RequestBody InvCategoryRequest request) {
        return ResponseEntity.ok(inventoryService.createCategory(request));
    }

    @GetMapping("/items")
    public ResponseEntity<List<Map<String, Object>>> listItems() {
        return ResponseEntity.ok(inventoryService.listItems());
    }

    @PostMapping("/items")
    public ResponseEntity<Map<String, Object>> createItem(@Valid @RequestBody InvItemRequest request) {
        return ResponseEntity.ok(inventoryService.createItem(request));
    }

    @GetMapping("/stock-lots")
    public ResponseEntity<List<Map<String, Object>>> listStockLots() {
        return ResponseEntity.ok(inventoryService.listStockLots());
    }

    @GetMapping("/stock-movements")
    public ResponseEntity<List<Map<String, Object>>> listStockMovements() {
        return ResponseEntity.ok(inventoryService.listStockMovements());
    }

    @PostMapping("/stock-lots")
    public ResponseEntity<Map<String, Object>> receiveStockLot(@Valid @RequestBody InvStockLotRequest request,
                                                               Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(inventoryService.receiveStockLot(userDetails.getId(), userDetails.getUsername(), request));
    }

    @GetMapping("/vendors")
    public ResponseEntity<List<Map<String, Object>>> listVendors() {
        return ResponseEntity.ok(inventoryService.listVendors());
    }

    @PostMapping("/vendors")
    public ResponseEntity<Map<String, Object>> createVendor(@Valid @RequestBody InvVendorRequest request) {
        return ResponseEntity.ok(inventoryService.createVendor(request));
    }

    @GetMapping("/requisitions")
    public ResponseEntity<List<Map<String, Object>>> listRequisitions() {
        return ResponseEntity.ok(inventoryService.listRequisitions());
    }

    @PostMapping("/requisitions")
    public ResponseEntity<Map<String, Object>> createRequisition(@Valid @RequestBody InvRequisitionRequest request,
                                                                 Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(inventoryService.createRequisition(userDetails.getId(), request));
    }

    @PatchMapping("/requisitions/{id}/review")
    public ResponseEntity<Map<String, Object>> reviewRequisition(@PathVariable Long id,
                                                                 @RequestBody InvRequisitionReviewRequest request,
                                                                 Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(inventoryService.reviewRequisition(id, userDetails.getId(), userDetails.getUsername(), request));
    }

    @GetMapping("/purchase-orders")
    public ResponseEntity<List<Map<String, Object>>> listPurchaseOrders() {
        return ResponseEntity.ok(inventoryService.listPurchaseOrders());
    }

    @PostMapping("/purchase-orders")
    public ResponseEntity<Map<String, Object>> createPurchaseOrder(@Valid @RequestBody InvPurchaseOrderRequest request,
                                                                   Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(inventoryService.createPurchaseOrder(userDetails.getId(), request));
    }

    @PatchMapping("/purchase-orders/{id}/receive")
    public ResponseEntity<Map<String, Object>> receivePurchaseOrder(@PathVariable Long id,
                                                                    @Valid @RequestBody InvPurchaseOrderReceiveRequest request,
                                                                    Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return ResponseEntity.ok(inventoryService.receivePurchaseOrder(id, userDetails.getId(), userDetails.getUsername(), request));
    }

    @GetMapping("/assets")
    public ResponseEntity<List<Map<String, Object>>> listAssets() {
        return ResponseEntity.ok(inventoryService.listAssets());
    }

    @PostMapping("/assets")
    public ResponseEntity<Map<String, Object>> createAsset(@Valid @RequestBody InvAssetRequest request) {
        return ResponseEntity.ok(inventoryService.createAsset(request));
    }

    @GetMapping("/maintenance-schedules")
    public ResponseEntity<List<Map<String, Object>>> listMaintenanceSchedules() {
        return ResponseEntity.ok(inventoryService.listMaintenanceSchedules());
    }

    @PostMapping("/assets/{assetId}/maintenance-schedules")
    public ResponseEntity<Map<String, Object>> createMaintenanceSchedule(@PathVariable Long assetId,
                                                                         @Valid @RequestBody InvMaintenanceRequest request) {
        return ResponseEntity.ok(inventoryService.createMaintenanceSchedule(assetId, request));
    }
}
