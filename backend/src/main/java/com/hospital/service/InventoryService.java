package com.hospital.service;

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
import com.hospital.entity.Department;
import com.hospital.entity.Facility;
import com.hospital.entity.InvAsset;
import com.hospital.entity.InvCategory;
import com.hospital.entity.InvItem;
import com.hospital.entity.InvMaintenanceSchedule;
import com.hospital.entity.InvPurchaseOrder;
import com.hospital.entity.InvRequisition;
import com.hospital.entity.InvStockLot;
import com.hospital.entity.InvStockMovement;
import com.hospital.entity.InvVendor;
import com.hospital.entity.User;
import com.hospital.enums.InvAssetStatus;
import com.hospital.enums.InvMaintenanceStatus;
import com.hospital.enums.InvPurchaseOrderStatus;
import com.hospital.enums.InvRequisitionStatus;
import com.hospital.enums.InvStockMovementType;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ConflictException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.FacilityRepository;
import com.hospital.repository.InvAssetRepository;
import com.hospital.repository.InvCategoryRepository;
import com.hospital.repository.InvItemRepository;
import com.hospital.repository.InvMaintenanceScheduleRepository;
import com.hospital.repository.InvPurchaseOrderRepository;
import com.hospital.repository.InvRequisitionRepository;
import com.hospital.repository.InvStockLotRepository;
import com.hospital.repository.InvStockMovementRepository;
import com.hospital.repository.InvVendorRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InvCategoryRepository invCategoryRepository;
    private final InvItemRepository invItemRepository;
    private final InvStockLotRepository invStockLotRepository;
    private final InvStockMovementRepository invStockMovementRepository;
    private final InvVendorRepository invVendorRepository;
    private final InvRequisitionRepository invRequisitionRepository;
    private final InvPurchaseOrderRepository invPurchaseOrderRepository;
    private final InvAssetRepository invAssetRepository;
    private final InvMaintenanceScheduleRepository invMaintenanceScheduleRepository;
    private final DepartmentRepository departmentRepository;
    private final FacilityRepository facilityRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public InventoryDashboardDTO getDashboard() {
        return InventoryDashboardDTO.builder()
                .categories(invCategoryRepository.count())
                .items(invItemRepository.count())
                .stockLots(invStockLotRepository.count())
                .totalUnitsOnHand(invStockLotRepository.sumQuantityOnHand())
                .lowStockLots(invStockLotRepository.countLowStockLots())
                .nearExpiryLots(invStockLotRepository.countNearExpiryLots(LocalDate.now(), LocalDate.now().plusDays(30)))
                .requestedRequisitions(invRequisitionRepository.countByStatus(InvRequisitionStatus.REQUESTED))
                .issuedPurchaseOrders(invPurchaseOrderRepository.countByStatus(InvPurchaseOrderStatus.ISSUED))
                .maintenanceDueAssets(invAssetRepository.countByNextMaintenanceDateLessThanEqual(LocalDate.now().plusDays(14)))
                .build();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listCategories() {
        return invCategoryRepository.findAllByOrderByNameAsc().stream().map(this::toCategoryMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createCategory(InvCategoryRequest request) {
        InvCategory category = invCategoryRepository.save(InvCategory.builder()
                .name(request.getName().trim())
                .description(trimToNull(request.getDescription()))
                .build());
        auditLogService.logAction("CREATE_INV_CATEGORY", "InvCategory", category.getId(), "Created category " + category.getName());
        return toCategoryMap(category);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listItems() {
        return invItemRepository.findAllByOrderByNameAsc().stream().map(this::toItemMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createItem(InvItemRequest request) {
        InvCategory category = invCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Inventory category not found"));
        InvItem item = invItemRepository.save(InvItem.builder()
                .category(category)
                .name(request.getName().trim())
                .sku(request.getSku().trim())
                .unit(request.getUnit().trim())
                .description(trimToNull(request.getDescription()))
                .reorderPoint(request.getReorderPoint() != null ? request.getReorderPoint() : 10)
                .build());
        auditLogService.logAction("CREATE_INV_ITEM", "InvItem", item.getId(), "Created inventory item " + item.getName());
        return toItemMap(item);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listStockLots() {
        return invStockLotRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toStockLotMap).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listStockMovements() {
        return invStockMovementRepository.findTop20ByOrderByCreatedAtDesc().stream().map(this::toStockMovementMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> receiveStockLot(Long actorUserId, String actorEmail, InvStockLotRequest request) {
        User actor = findUser(actorUserId);
        InvItem item = findItem(request.getItemId());
        Facility facility = findFacility(request.getFacilityId());

        InvStockLot lot = invStockLotRepository.findByItemIdAndFacilityIdAndBatchNumberAndExpiryDate(
                        item.getId(),
                        facility != null ? facility.getId() : null,
                        request.getBatchNumber().trim(),
                        request.getExpiryDate())
                .orElseGet(() -> InvStockLot.builder()
                        .item(item)
                        .facility(facility)
                        .batchNumber(request.getBatchNumber().trim())
                        .expiryDate(request.getExpiryDate())
                        .quantityOnHand(0)
                        .build());

        lot.setQuantityOnHand(lot.getQuantityOnHand() + request.getQuantity());
        lot = invStockLotRepository.save(lot);
        createMovement(lot, actor, InvStockMovementType.RECEIPT, request.getQuantity(), request.getNotes());
        auditLogService.logAction("RECEIVE_STOCK", "InvStockLot", lot.getId(),
                "User " + actorEmail + " received " + request.getQuantity() + " units into " + lot.getBatchNumber());
        return toStockLotMap(lot);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listVendors() {
        return invVendorRepository.findAllByOrderByNameAsc().stream().map(this::toVendorMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createVendor(InvVendorRequest request) {
        InvVendor vendor = invVendorRepository.save(InvVendor.builder()
                .name(request.getName().trim())
                .contactName(trimToNull(request.getContactName()))
                .contactPhone(trimToNull(request.getContactPhone()))
                .contactEmail(trimToNull(request.getContactEmail()))
                .build());
        auditLogService.logAction("CREATE_VENDOR", "InvVendor", vendor.getId(), "Created vendor " + vendor.getName());
        return toVendorMap(vendor);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listRequisitions() {
        return invRequisitionRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toRequisitionMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createRequisition(Long actorUserId, InvRequisitionRequest request) {
        User actor = findUser(actorUserId);
        InvRequisition requisition = invRequisitionRepository.save(InvRequisition.builder()
                .department(findDepartment(request.getDepartmentId()))
                .facility(findFacility(request.getFacilityId()))
                .item(findItem(request.getItemId()))
                .requestedBy(actor)
                .status(InvRequisitionStatus.REQUESTED)
                .quantityRequested(request.getQuantityRequested())
                .reason(request.getReason().trim())
                .neededBy(request.getNeededBy())
                .notes(trimToNull(request.getNotes()))
                .build());
        auditLogService.logAction("CREATE_REQUISITION", "InvRequisition", requisition.getId(),
                "Created requisition for " + requisition.getItem().getName());
        return toRequisitionMap(requisition);
    }

    @Transactional
    public Map<String, Object> reviewRequisition(Long requisitionId,
                                                 Long actorUserId,
                                                 String actorEmail,
                                                 InvRequisitionReviewRequest request) {
        InvRequisition requisition = invRequisitionRepository.findById(requisitionId)
                .orElseThrow(() -> new NotFoundException("Requisition not found"));
        User actor = findUser(actorUserId);
        InvRequisitionStatus nextStatus = parseRequisitionStatus(request.getStatus());

        requisition.setReviewedBy(actor);
        requisition.setReviewedAt(LocalDateTime.now());
        requisition.setNotes(trimToNull(request.getNotes()));

        if (nextStatus == InvRequisitionStatus.APPROVED || nextStatus == InvRequisitionStatus.FULFILLED) {
            if (request.getQuantityApproved() == null || request.getQuantityApproved() < 1) {
                throw new BadRequestException("Approved quantity is required");
            }
            requisition.setQuantityApproved(request.getQuantityApproved());
        }
        if (nextStatus == InvRequisitionStatus.FULFILLED) {
            fulfillRequisition(requisition, actor, request.getNotes());
        }

        requisition.setStatus(nextStatus);
        requisition = invRequisitionRepository.save(requisition);
        auditLogService.logAction("REVIEW_REQUISITION", "InvRequisition", requisition.getId(),
                "User " + actorEmail + " changed requisition to " + nextStatus);
        return toRequisitionMap(requisition);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listPurchaseOrders() {
        return invPurchaseOrderRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toPurchaseOrderMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createPurchaseOrder(Long actorUserId, InvPurchaseOrderRequest request) {
        User actor = findUser(actorUserId);
        InvPurchaseOrder purchaseOrder = invPurchaseOrderRepository.save(InvPurchaseOrder.builder()
                .vendor(invVendorRepository.findById(request.getVendorId())
                        .orElseThrow(() -> new NotFoundException("Vendor not found")))
                .facility(findFacility(request.getFacilityId()))
                .item(findItem(request.getItemId()))
                .createdBy(actor)
                .poNumber(buildPoNumber())
                .status(InvPurchaseOrderStatus.ISSUED)
                .quantityOrdered(request.getQuantityOrdered())
                .unitCost(request.getUnitCost())
                .expectedAt(request.getExpectedAt())
                .notes(trimToNull(request.getNotes()))
                .build());
        auditLogService.logAction("CREATE_PO", "InvPurchaseOrder", purchaseOrder.getId(),
                "Created purchase order " + purchaseOrder.getPoNumber());
        return toPurchaseOrderMap(purchaseOrder);
    }

    @Transactional
    public Map<String, Object> receivePurchaseOrder(Long purchaseOrderId,
                                                    Long actorUserId,
                                                    String actorEmail,
                                                    InvPurchaseOrderReceiveRequest request) {
        InvPurchaseOrder purchaseOrder = invPurchaseOrderRepository.findById(purchaseOrderId)
                .orElseThrow(() -> new NotFoundException("Purchase order not found"));
        User actor = findUser(actorUserId);

        int nextQuantityReceived = purchaseOrder.getQuantityReceived() + request.getQuantityReceived();
        if (nextQuantityReceived > purchaseOrder.getQuantityOrdered()) {
            throw new ConflictException("Received quantity exceeds ordered quantity");
        }

        purchaseOrder.setQuantityReceived(nextQuantityReceived);
        purchaseOrder.setReceivedBy(actor);
        purchaseOrder.setReceivedAt(LocalDateTime.now());
        purchaseOrder.setStatus(nextQuantityReceived == purchaseOrder.getQuantityOrdered()
                ? InvPurchaseOrderStatus.RECEIVED
                : InvPurchaseOrderStatus.PARTIALLY_RECEIVED);
        purchaseOrder = invPurchaseOrderRepository.save(purchaseOrder);

        final InvItem receivedItem = purchaseOrder.getItem();
        final Facility receivedFacility = purchaseOrder.getFacility();

        InvStockLot lot = invStockLotRepository.findByItemIdAndFacilityIdAndBatchNumberAndExpiryDate(
                        receivedItem.getId(),
                        receivedFacility != null ? receivedFacility.getId() : null,
                        request.getBatchNumber().trim(),
                        request.getExpiryDate())
                .orElseGet(() -> InvStockLot.builder()
                        .item(receivedItem)
                        .facility(receivedFacility)
                        .batchNumber(request.getBatchNumber().trim())
                        .expiryDate(request.getExpiryDate())
                        .quantityOnHand(0)
                        .build());

        lot.setQuantityOnHand(lot.getQuantityOnHand() + request.getQuantityReceived());
        lot = invStockLotRepository.save(lot);
        createMovement(lot, actor, InvStockMovementType.PURCHASE_ORDER_RECEIPT, request.getQuantityReceived(), request.getNotes());

        auditLogService.logAction("RECEIVE_PO", "InvPurchaseOrder", purchaseOrder.getId(),
                "User " + actorEmail + " received PO " + purchaseOrder.getPoNumber());
        return toPurchaseOrderMap(purchaseOrder);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listAssets() {
        return invAssetRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toAssetMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createAsset(InvAssetRequest request) {
        InvAsset asset = invAssetRepository.save(InvAsset.builder()
                .vendor(request.getVendorId() != null ? invVendorRepository.findById(request.getVendorId())
                        .orElseThrow(() -> new NotFoundException("Vendor not found")) : null)
                .facility(findFacility(request.getFacilityId()))
                .department(findDepartment(request.getDepartmentId()))
                .assetTag(request.getAssetTag().trim())
                .name(request.getName().trim())
                .serialNumber(trimToNull(request.getSerialNumber()))
                .status(request.getStatus() != null ? InvAssetStatus.valueOf(request.getStatus().trim().toUpperCase()) : InvAssetStatus.ACTIVE)
                .nextMaintenanceDate(request.getNextMaintenanceDate())
                .notes(trimToNull(request.getNotes()))
                .build());
        auditLogService.logAction("CREATE_ASSET", "InvAsset", asset.getId(), "Created asset " + asset.getAssetTag());
        return toAssetMap(asset);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listMaintenanceSchedules() {
        return invMaintenanceScheduleRepository.findAllByOrderByDueDateAsc().stream().map(this::toMaintenanceMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createMaintenanceSchedule(Long assetId, InvMaintenanceRequest request) {
        InvAsset asset = invAssetRepository.findById(assetId)
                .orElseThrow(() -> new NotFoundException("Asset not found"));
        asset.setNextMaintenanceDate(request.getDueDate());
        invAssetRepository.save(asset);

        InvMaintenanceSchedule schedule = invMaintenanceScheduleRepository.save(InvMaintenanceSchedule.builder()
                .asset(asset)
                .status(request.getDueDate().isBefore(LocalDate.now()) ? InvMaintenanceStatus.OVERDUE : InvMaintenanceStatus.SCHEDULED)
                .dueDate(request.getDueDate())
                .notes(trimToNull(request.getNotes()))
                .build());
        auditLogService.logAction("CREATE_MAINTENANCE", "InvMaintenanceSchedule", schedule.getId(),
                "Created maintenance schedule for asset " + asset.getAssetTag());
        return toMaintenanceMap(schedule);
    }

    private void fulfillRequisition(InvRequisition requisition, User actor, String notes) {
        int remaining = requisition.getQuantityApproved();
        Long facilityId = requisition.getFacility() != null ? requisition.getFacility().getId() : null;
        List<InvStockLot> lots = invStockLotRepository.findAllocatableLots(requisition.getItem().getId(), facilityId);
        for (InvStockLot lot : lots) {
            if (remaining <= 0) {
                break;
            }
            int quantityFromLot = Math.min(remaining, lot.getQuantityOnHand());
            lot.setQuantityOnHand(lot.getQuantityOnHand() - quantityFromLot);
            createMovement(lot, actor, InvStockMovementType.REQUISITION_FULFILLMENT, -quantityFromLot, notes);
            remaining -= quantityFromLot;
        }
        if (remaining > 0) {
            throw new ConflictException("Not enough stock to fulfill requisition");
        }
    }

    private void createMovement(InvStockLot stockLot, User actor, InvStockMovementType movementType, int quantityChange, String notes) {
        invStockMovementRepository.save(InvStockMovement.builder()
                .stockLot(stockLot)
                .performedBy(actor)
                .movementType(movementType)
                .quantityChange(quantityChange)
                .resultingQuantityOnHand(stockLot.getQuantityOnHand())
                .notes(trimToNull(notes))
                .build());
    }

    private InvItem findItem(Long itemId) {
        return invItemRepository.findById(itemId).orElseThrow(() -> new NotFoundException("Inventory item not found"));
    }

    private Facility findFacility(Long facilityId) {
        if (facilityId == null) {
            return null;
        }
        return facilityRepository.findById(facilityId).orElseThrow(() -> new NotFoundException("Facility not found"));
    }

    private Department findDepartment(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId).orElseThrow(() -> new NotFoundException("Department not found"));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }

    private InvRequisitionStatus parseRequisitionStatus(String value) {
        try {
            return InvRequisitionStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Unsupported requisition status: " + value);
        }
    }

    private String buildPoNumber() {
        return "PO-" + System.currentTimeMillis();
    }

    private Map<String, Object> toCategoryMap(InvCategory category) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", category.getId());
        result.put("name", category.getName());
        result.put("description", category.getDescription());
        return result;
    }

    private Map<String, Object> toItemMap(InvItem item) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", item.getId());
        result.put("name", item.getName());
        result.put("sku", item.getSku());
        result.put("unit", item.getUnit());
        result.put("description", item.getDescription());
        result.put("reorderPoint", item.getReorderPoint());
        result.put("categoryId", item.getCategory().getId());
        result.put("categoryName", item.getCategory().getName());
        return result;
    }

    private Map<String, Object> toStockLotMap(InvStockLot stockLot) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", stockLot.getId());
        result.put("itemId", stockLot.getItem().getId());
        result.put("itemName", stockLot.getItem().getName());
        result.put("sku", stockLot.getItem().getSku());
        result.put("unit", stockLot.getItem().getUnit());
        result.put("batchNumber", stockLot.getBatchNumber());
        result.put("facilityName", stockLot.getFacility() != null ? stockLot.getFacility().getName() : "All Facilities");
        result.put("expiryDate", stockLot.getExpiryDate());
        result.put("quantityOnHand", stockLot.getQuantityOnHand());
        result.put("reorderPoint", stockLot.getItem().getReorderPoint());
        result.put("createdAt", stockLot.getCreatedAt());
        return result;
    }

    private Map<String, Object> toStockMovementMap(InvStockMovement movement) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", movement.getId());
        result.put("itemName", movement.getStockLot().getItem().getName());
        result.put("batchNumber", movement.getStockLot().getBatchNumber());
        result.put("movementType", movement.getMovementType());
        result.put("quantityChange", movement.getQuantityChange());
        result.put("resultingQuantityOnHand", movement.getResultingQuantityOnHand());
        result.put("performedByEmail", movement.getPerformedBy() != null ? movement.getPerformedBy().getEmail() : null);
        result.put("notes", movement.getNotes());
        result.put("createdAt", movement.getCreatedAt());
        return result;
    }

    private Map<String, Object> toVendorMap(InvVendor vendor) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", vendor.getId());
        result.put("name", vendor.getName());
        result.put("contactName", vendor.getContactName());
        result.put("contactPhone", vendor.getContactPhone());
        result.put("contactEmail", vendor.getContactEmail());
        return result;
    }

    private Map<String, Object> toRequisitionMap(InvRequisition requisition) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", requisition.getId());
        result.put("departmentName", requisition.getDepartment() != null ? requisition.getDepartment().getName() : null);
        result.put("facilityName", requisition.getFacility() != null ? requisition.getFacility().getName() : null);
        result.put("itemName", requisition.getItem().getName());
        result.put("requestedByEmail", requisition.getRequestedBy() != null ? requisition.getRequestedBy().getEmail() : null);
        result.put("reviewedByEmail", requisition.getReviewedBy() != null ? requisition.getReviewedBy().getEmail() : null);
        result.put("status", requisition.getStatus());
        result.put("quantityRequested", requisition.getQuantityRequested());
        result.put("quantityApproved", requisition.getQuantityApproved());
        result.put("reason", requisition.getReason());
        result.put("neededBy", requisition.getNeededBy());
        result.put("notes", requisition.getNotes());
        result.put("reviewedAt", requisition.getReviewedAt());
        result.put("createdAt", requisition.getCreatedAt());
        return result;
    }

    private Map<String, Object> toPurchaseOrderMap(InvPurchaseOrder purchaseOrder) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", purchaseOrder.getId());
        result.put("poNumber", purchaseOrder.getPoNumber());
        result.put("vendorName", purchaseOrder.getVendor().getName());
        result.put("facilityName", purchaseOrder.getFacility() != null ? purchaseOrder.getFacility().getName() : null);
        result.put("itemName", purchaseOrder.getItem().getName());
        result.put("status", purchaseOrder.getStatus());
        result.put("quantityOrdered", purchaseOrder.getQuantityOrdered());
        result.put("quantityReceived", purchaseOrder.getQuantityReceived());
        result.put("unitCost", purchaseOrder.getUnitCost());
        result.put("expectedAt", purchaseOrder.getExpectedAt());
        result.put("receivedAt", purchaseOrder.getReceivedAt());
        result.put("createdAt", purchaseOrder.getCreatedAt());
        return result;
    }

    private Map<String, Object> toAssetMap(InvAsset asset) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", asset.getId());
        result.put("assetTag", asset.getAssetTag());
        result.put("name", asset.getName());
        result.put("serialNumber", asset.getSerialNumber());
        result.put("status", asset.getStatus());
        result.put("vendorName", asset.getVendor() != null ? asset.getVendor().getName() : null);
        result.put("facilityName", asset.getFacility() != null ? asset.getFacility().getName() : null);
        result.put("departmentName", asset.getDepartment() != null ? asset.getDepartment().getName() : null);
        result.put("nextMaintenanceDate", asset.getNextMaintenanceDate());
        result.put("lastMaintenanceAt", asset.getLastMaintenanceAt());
        result.put("notes", asset.getNotes());
        return result;
    }

    private Map<String, Object> toMaintenanceMap(InvMaintenanceSchedule schedule) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", schedule.getId());
        result.put("assetId", schedule.getAsset().getId());
        result.put("assetTag", schedule.getAsset().getAssetTag());
        result.put("assetName", schedule.getAsset().getName());
        result.put("status", schedule.getStatus());
        result.put("dueDate", schedule.getDueDate());
        result.put("completedAt", schedule.getCompletedAt());
        result.put("notes", schedule.getNotes());
        return result;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
