package com.hospital.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.AppointmentRequest;
import com.hospital.dto.AppointmentDTO;
import com.hospital.enums.AppointmentStatus;
import com.hospital.enums.PaymentStatus;
import com.hospital.repository.UserRepository;
import com.hospital.security.JwtUtils;
import com.hospital.security.UserDetailsServiceImpl;
import com.hospital.security.UserDetailsImpl;
import com.hospital.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppointmentController.class)
@AutoConfigureMockMvc
public class AppointmentControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockBean
        private AppointmentService appointmentService;

        // Required to satisfy security config dependencies even when filters are
        // disabled
        @MockBean
        private JwtUtils jwtUtils;
        @MockBean
        private UserDetailsServiceImpl userDetailsService;
        @MockBean
        private UserRepository userRepository;

        @Test
        void bookAppointment_ValidRequest_ReturnsOk() throws Exception {
                AppointmentRequest request = new AppointmentRequest();
                request.setPatientProfileId(1L);
                request.setDoctorId(2L);
                request.setDepartmentId(3L);
                request.setSlotId(4L);
                request.setAppointmentDate(LocalDate.now());
                request.setReason("Follow-up visit");

                UserDetailsImpl userDetails = UserDetailsImpl.builder()
                                .id(1L)
                                .email("testpatient@example.com")
                                .password("password")
                                .authorities(List.of(new SimpleGrantedAuthority("ROLE_PATIENT")))
                                .build();

                AppointmentDTO mockResponse = AppointmentDTO.builder().build();
                mockResponse.setId(100L);
                mockResponse.setBookingCode("APP-12345");
                mockResponse.setStatus(AppointmentStatus.PENDING);
                mockResponse.setPaymentStatus(PaymentStatus.PENDING_PAYMENT);

                // SecurityContext interceptor isn't fully active with addFilters=false
                // but UserDetails injection would normally extract the ID.
                // We'll mock the 'any' long id since we bypass real auth filter injection here.
                when(appointmentService.bookAppointment(any(), any(AppointmentRequest.class)))
                                .thenReturn(mockResponse);

                mockMvc.perform(post("/api/appointments")
                                .with(SecurityMockMvcRequestPostProcessors.user(userDetails))
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andDo(org.springframework.test.web.servlet.result.MockMvcResultHandlers.print())
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(100))
                                .andExpect(jsonPath("$.bookingCode").value("APP-12345"));
        }
}
