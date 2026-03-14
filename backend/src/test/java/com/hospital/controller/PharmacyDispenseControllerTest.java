package com.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.PharmacyDashboardDTO;
import com.hospital.dto.PharmacyDispenseDTO;
import com.hospital.dto.PharmacyDispenseStatusUpdateRequest;
import com.hospital.enums.RxDispenseStatus;
import com.hospital.repository.UserRepository;
import com.hospital.security.JwtUtils;
import com.hospital.security.UserDetailsImpl;
import com.hospital.security.UserDetailsServiceImpl;
import com.hospital.service.PharmacyDispenseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PharmacyDispenseController.class)
@AutoConfigureMockMvc
class PharmacyDispenseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PharmacyDispenseService pharmacyDispenseService;
    @MockBean
    private JwtUtils jwtUtils;
    @MockBean
    private UserDetailsServiceImpl userDetailsService;
    @MockBean
    private UserRepository userRepository;

    @Test
    void getDashboardStats_returnsOkForStaff() throws Exception {
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(2L)
                .email("staff@hospital.com")
                .password("password")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_STAFF")))
                .build();

        when(pharmacyDispenseService.getDashboardStats()).thenReturn(PharmacyDashboardDTO.builder()
                .totalDispenses(10)
                .pendingVerification(4)
                .verified(2)
                .readyForPickup(1)
                .dispensed(3)
                .cancelled(0)
                .build());

        mockMvc.perform(get("/api/pharmacy/dashboard")
                        .with(SecurityMockMvcRequestPostProcessors.user(userDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDispenses").value(10))
                .andExpect(jsonPath("$.pendingVerification").value(4));
    }

    @Test
    void updateStatus_returnsUpdatedDispense() throws Exception {
        UserDetailsImpl userDetails = UserDetailsImpl.builder()
                .id(2L)
                .email("staff@hospital.com")
                .password("password")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_STAFF")))
                .build();

        when(pharmacyDispenseService.updateStatus(anyLong(), anyLong(), any(), any(PharmacyDispenseStatusUpdateRequest.class)))
                .thenReturn(PharmacyDispenseDTO.builder()
                        .id(70L)
                        .status(RxDispenseStatus.READY_FOR_PICKUP)
                        .bookingCode("APP-1001")
                        .patientName("John Doe")
                        .build());

        mockMvc.perform(patch("/api/pharmacy/dispenses/70/status")
                        .with(SecurityMockMvcRequestPostProcessors.user(userDetails))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(PharmacyDispenseStatusUpdateRequest.builder()
                                .status(RxDispenseStatus.READY_FOR_PICKUP)
                                .build())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(70))
                .andExpect(jsonPath("$.status").value("READY_FOR_PICKUP"))
                .andExpect(jsonPath("$.bookingCode").value("APP-1001"));
    }
}
