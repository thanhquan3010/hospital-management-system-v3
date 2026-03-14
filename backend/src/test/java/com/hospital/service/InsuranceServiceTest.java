package com.hospital.service;

import com.hospital.dto.InsPayerRequest;
import com.hospital.dto.InsPolicyRequest;
import com.hospital.entity.*;
import com.hospital.enums.InsClaimStatus;

import com.hospital.exception.BadRequestException;
import com.hospital.exception.ConflictException;

import com.hospital.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InsuranceServiceTest {

    @Mock private InsPayerRepository insPayerRepository;
    @Mock private InsPolicyRepository insPolicyRepository;
    @Mock private InsEligibilityCheckRepository insEligibilityCheckRepository;
    @Mock private InsPriorAuthorizationRepository insPriorAuthorizationRepository;
    @Mock private InsClaimRepository insClaimRepository;
    @Mock private InsClaimDenialRepository insClaimDenialRepository;
    @Mock private PatientProfileRepository patientProfileRepository;
    @Mock private AppointmentRepository appointmentRepository;
    @Mock private InvoiceRepository invoiceRepository;
    @Mock private PrescriptionRepository prescriptionRepository;
    @Mock private UserRepository userRepository;
    @Mock private NotificationService notificationService;
    @Mock private AuditLogService auditLogService;

    @InjectMocks private InsuranceService insuranceService;

    private PatientProfile patient;
    private InsPayer payer;
    private InsPolicy policy;
    private User actor;

    @BeforeEach
    void setUp() {
        User user = new User();
        user.setId(1L);

        patient = new PatientProfile();
        patient.setId(10L);
        patient.setUser(user);
        patient.setFullName("John Doe");

        payer = InsPayer.builder().id(1L).name("BlueCross").payerCode("BC001").isActive(true).build();

        policy = InsPolicy.builder()
                .id(1L).patientProfile(patient).payer(payer)
                .policyNumber("POL-001").memberNumber("MEM-001").planName("Gold")
                .coverageStart(LocalDate.now().minusMonths(6))
                .coverageEnd(LocalDate.now().plusMonths(6))
                .active(true).build();

        actor = new User();
        actor.setId(2L);
        actor.setEmail("admin@hospital.com");
    }

    @Test
    void createPayer_Success() {
        InsPayerRequest request = new InsPayerRequest();
        request.setName("BlueCross");
        request.setPayerCode("BC001");

        when(insPayerRepository.save(any(InsPayer.class))).thenAnswer(inv -> {
            InsPayer p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        var result = insuranceService.createPayer(request);
        assertNotNull(result);
        assertEquals("BlueCross", result.get("name"));
        verify(auditLogService).logAction(eq("CREATE_PAYER"), any(), any(), anyString());
    }

    @Test
    void createPolicy_Success() {
        InsPolicyRequest request = new InsPolicyRequest();
        request.setPatientProfileId(10L);
        request.setPayerId(1L);
        request.setPolicyNumber("POL-001");
        request.setMemberNumber("MEM-001");
        request.setPlanName("Gold");
        request.setCoverageStart(LocalDate.now());
        request.setCoverageEnd(LocalDate.now().plusMonths(12));

        when(patientProfileRepository.findById(10L)).thenReturn(Optional.of(patient));
        when(insPayerRepository.findById(1L)).thenReturn(Optional.of(payer));
        when(insPolicyRepository.save(any(InsPolicy.class))).thenAnswer(inv -> {
            InsPolicy p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        var result = insuranceService.createPolicy(request);
        assertNotNull(result);
        assertEquals("POL-001", result.get("policyNumber"));
    }

    @Test
    void createPolicy_Fails_WhenEndBeforeStart() {
        InsPolicyRequest request = new InsPolicyRequest();
        request.setCoverageStart(LocalDate.now().plusMonths(1));
        request.setCoverageEnd(LocalDate.now().minusMonths(1));

        assertThrows(BadRequestException.class, () -> insuranceService.createPolicy(request));
    }

    @Test
    void submitClaim_Fails_WhenNotReady() {
        InsClaim claim = InsClaim.builder().id(1L).status(InsClaimStatus.SCRUB_FAILED).build();
        when(insClaimRepository.findById(1L)).thenReturn(Optional.of(claim));

        assertThrows(ConflictException.class, () ->
                insuranceService.submitClaim(1L, "admin@hospital.com"));
    }

    @Test
    void submitClaim_Success() {
        InsClaim claim = InsClaim.builder().id(1L).claimNumber("CLM-1")
                .status(InsClaimStatus.READY_TO_SUBMIT).build();
        when(insClaimRepository.findById(1L)).thenReturn(Optional.of(claim));
        when(insClaimRepository.save(any(InsClaim.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = insuranceService.submitClaim(1L, "admin@hospital.com");
        assertEquals(InsClaimStatus.SUBMITTED, result.get("status"));
    }
}
