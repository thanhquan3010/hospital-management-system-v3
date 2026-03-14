package com.hospital.service;

import com.hospital.dto.InvCategoryRequest;
import com.hospital.dto.InvItemRequest;
import com.hospital.entity.*;


import com.hospital.exception.NotFoundException;
import com.hospital.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InventoryServiceTest {

    @Mock private InvCategoryRepository invCategoryRepository;
    @Mock private InvItemRepository invItemRepository;
    @Mock private InvStockLotRepository invStockLotRepository;
    @Mock private InvStockMovementRepository invStockMovementRepository;
    @Mock private InvVendorRepository invVendorRepository;
    @Mock private InvRequisitionRepository invRequisitionRepository;
    @Mock private InvPurchaseOrderRepository invPurchaseOrderRepository;
    @Mock private InvAssetRepository invAssetRepository;
    @Mock private InvMaintenanceScheduleRepository invMaintenanceScheduleRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private FacilityRepository facilityRepository;
    @Mock private UserRepository userRepository;
    @Mock private AuditLogService auditLogService;

    @InjectMocks private InventoryService inventoryService;

    private InvCategory category;
    private InvItem item;
    private User actor;

    @BeforeEach
    void setUp() {
        category = InvCategory.builder().id(1L).name("Medical Supplies").build();
        item = InvItem.builder().id(1L).name("Gauze").sku("GAU-001").unit("Box")
                .category(category).reorderPoint(10).build();
        actor = new User();
        actor.setId(1L);
        actor.setEmail("admin@hospital.com");
    }

    @Test
    void createCategory_Success() {
        InvCategoryRequest request = new InvCategoryRequest();
        request.setName("Medical Supplies");

        when(invCategoryRepository.save(any(InvCategory.class))).thenAnswer(inv -> {
            InvCategory c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        var result = inventoryService.createCategory(request);
        assertNotNull(result);
        assertEquals("Medical Supplies", result.get("name"));
        verify(auditLogService).logAction(eq("CREATE_INV_CATEGORY"), any(), any(), anyString());
    }

    @Test
    void createItem_Success() {
        InvItemRequest request = new InvItemRequest();
        request.setCategoryId(1L);
        request.setName("Gauze");
        request.setSku("GAU-001");
        request.setUnit("Box");

        when(invCategoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(invItemRepository.save(any(InvItem.class))).thenAnswer(inv -> {
            InvItem i = inv.getArgument(0);
            i.setId(1L);
            i.setCategory(category);
            return i;
        });

        var result = inventoryService.createItem(request);
        assertNotNull(result);
        assertEquals("Gauze", result.get("name"));
    }

    @Test
    void createItem_Fails_WhenCategoryNotFound() {
        InvItemRequest request = new InvItemRequest();
        request.setCategoryId(999L);
        request.setName("Test");
        request.setSku("T-001");
        request.setUnit("pcs");

        when(invCategoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> inventoryService.createItem(request));
    }

    @Test
    void listCategories_ReturnsAll() {
        when(invCategoryRepository.findAllByOrderByNameAsc()).thenReturn(List.of(category));

        var result = inventoryService.listCategories();
        assertEquals(1, result.size());
        assertEquals("Medical Supplies", result.get(0).get("name"));
    }
}
