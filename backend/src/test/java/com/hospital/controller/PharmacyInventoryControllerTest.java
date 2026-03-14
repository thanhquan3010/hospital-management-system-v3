package com.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.PharmacyInventoryBatchDTO;
import com.hospital.dto.PharmacyInventoryOverviewDTO;
import com.hospital.repository.UserRepository;
import com.hospital.security.JwtUtils;
import com.hospital.security.UserDetailsImpl;
import com.hospital.security.UserDetailsServiceImpl;
import com.hospital.service.PharmacyInventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PharmacyInventoryController.class)
@AutoConfigureMockMvc
class PharmacyInventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PharmacyInventoryService pharmacyInventoryService;
    @MockBean
    private JwtUtils jwtUtils;
    @MockBean
    private UserDetailsServiceImpl userDetailsService;
    @MockBean
    private UserRepository userRepository;

    @Test
    void getOverview_returnsInventoryStats() throws Exception {
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(2L)
                .email("staff@hospital.com")
                .password("password")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_STAFF")))
                .build();

        when(pharmacyInventoryService.getOverview()).thenReturn(PharmacyInventoryOverviewDTO.builder()
                .totalBatches(4)
                .totalUnitsOnHand(120)
                .lowStockBatches(1)
                .nearExpiryBatches(2)
                .expiredBatches(0)
                .build());

        mockMvc.perform(get("/api/pharmacy/inventory/overview")
                        .with(SecurityMockMvcRequestPostProcessors.user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalBatches").value(4))
                .andExpect(jsonPath("$.totalUnitsOnHand").value(120));
    }

    @Test
    void createBatch_returnsCreatedBatch() throws Exception {
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(2L)
                .email("staff@hospital.com")
                .password("password")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_STAFF")))
                .build();

        when(pharmacyInventoryService.createBatch(anyLong(), any(), any()))
                .thenReturn(PharmacyInventoryBatchDTO.builder()
                        .id(10L)
                        .medicationId(5L)
                        .medicationName("Paracetamol 500mg")
                        .batchNumber("LOT-2026-001")
                        .expiryDate(LocalDate.of(2026, 12, 31))
                        .quantityReceived(100)
                        .quantityOnHand(100)
                        .facilityName("Main Campus")
                        .build());

        mockMvc.perform(post("/api/pharmacy/inventory/batches")
                        .with(SecurityMockMvcRequestPostProcessors.user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new InventoryBatchPayload())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.medicationName").value("Paracetamol 500mg"))
                .andExpect(jsonPath("$.batchNumber").value("LOT-2026-001"));
    }

    private static class InventoryBatchPayload {
        public final Long medicationId = 5L;
        public final Long facilityId = 1L;
        public final String batchNumber = "LOT-2026-001";
        public final String expiryDate = "2026-12-31";
        public final Integer quantityReceived = 100;
        public final Integer lowStockThreshold = 15;
        public final String notes = "Initial receipt";
    }
}
