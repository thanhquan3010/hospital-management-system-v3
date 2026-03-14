package com.hospital.service;

import com.hospital.dto.HrStaffProfileRequest;
import com.hospital.entity.*;
import com.hospital.enums.HrLeaveRequestStatus;

import com.hospital.enums.NotificationType;
import com.hospital.exception.ConflictException;

import com.hospital.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HrServiceTest {

    @Mock private HrStaffProfileRepository hrStaffProfileRepository;
    @Mock private HrCredentialRepository hrCredentialRepository;
    @Mock private HrShiftTemplateRepository hrShiftTemplateRepository;
    @Mock private HrShiftAssignmentRepository hrShiftAssignmentRepository;
    @Mock private HrLeaveRequestRepository hrLeaveRequestRepository;
    @Mock private UserRepository userRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private FacilityRepository facilityRepository;
    @Mock private NotificationService notificationService;
    @Mock private AuditLogService auditLogService;

    @InjectMocks private HrService hrService;

    private User user;
    private HrStaffProfile staff;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setEmail("staff@hospital.com");

        staff = HrStaffProfile.builder()
                .id(1L).fullName("Jane Nurse").staffCode("NRS-001")
                .roleTitle("Registered Nurse").user(user).build();
    }

    @Test
    void createStaffProfile_Success() {
        HrStaffProfileRequest request = new HrStaffProfileRequest();
        request.setFullName("Jane Nurse");
        request.setStaffCode("NRS-001");
        request.setRoleTitle("Registered Nurse");

        when(hrStaffProfileRepository.save(any(HrStaffProfile.class))).thenAnswer(inv -> {
            HrStaffProfile p = inv.getArgument(0);
            p.setId(1L);
            return p;
        });

        var result = hrService.createStaffProfile(request);
        assertNotNull(result);
        assertEquals("Jane Nurse", result.get("fullName"));
        verify(auditLogService).logAction(eq("CREATE_STAFF_PROFILE"), any(), any(), anyString());
    }

    @Test
    void createShiftAssignment_Fails_WhenExpiredCredential() {
        HrCredential expiredCred = HrCredential.builder()
                .id(1L).staffProfile(staff).credentialType("RN License")
                .expiryDate(LocalDate.now().minusDays(10)).build();

        when(hrStaffProfileRepository.findById(1L)).thenReturn(Optional.of(staff));
        when(hrCredentialRepository.findByStaffProfileId(1L)).thenReturn(List.of(expiredCred));

        com.hospital.dto.HrShiftAssignmentRequest request = new com.hospital.dto.HrShiftAssignmentRequest();
        request.setStaffProfileId(1L);
        request.setShiftTemplateId(1L);
        request.setShiftDate(LocalDate.now().plusDays(1));

        assertThrows(ConflictException.class, () -> hrService.createShiftAssignment(1L, request));
    }

    @Test
    void listStaffProfiles_ReturnsAll() {
        when(hrStaffProfileRepository.findAllByOrderByFullNameAsc()).thenReturn(List.of(staff));

        var result = hrService.listStaffProfiles();
        assertEquals(1, result.size());
        assertEquals("NRS-001", result.get(0).get("staffCode"));
    }

    @Test
    void updateLeaveRequestStatus_NotifiesStaff() {
        HrLeaveRequest leave = HrLeaveRequest.builder()
                .id(1L).staffProfile(staff).status(HrLeaveRequestStatus.REQUESTED)
                .leaveType("ANNUAL").reason("Vacation").build();

        when(hrLeaveRequestRepository.findById(1L)).thenReturn(Optional.of(leave));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(hrLeaveRequestRepository.save(any(HrLeaveRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        com.hospital.dto.HrLeaveStatusUpdateRequest request = new com.hospital.dto.HrLeaveStatusUpdateRequest();
        request.setStatus("APPROVED");

        hrService.updateLeaveRequestStatus(1L, 1L, "admin@hospital.com", request);

        verify(notificationService).createNotification(eq(1L), eq(NotificationType.SYSTEM_ALERT),
                eq("Leave request updated"), anyString(), eq(1L), eq("HR_LEAVE"));
    }
}
