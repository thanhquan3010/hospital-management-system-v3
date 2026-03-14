package com.hospital.service;

import com.hospital.dto.HrCredentialRequest;
import com.hospital.dto.HrDashboardDTO;
import com.hospital.dto.HrLeaveRequestCreateRequest;
import com.hospital.dto.HrLeaveStatusUpdateRequest;
import com.hospital.dto.HrShiftAssignmentRequest;
import com.hospital.dto.HrShiftStatusUpdateRequest;
import com.hospital.dto.HrShiftTemplateRequest;
import com.hospital.dto.HrStaffProfileRequest;
import com.hospital.entity.Department;
import com.hospital.entity.Facility;
import com.hospital.entity.HrCredential;
import com.hospital.entity.HrLeaveRequest;
import com.hospital.entity.HrShiftAssignment;
import com.hospital.entity.HrShiftTemplate;
import com.hospital.entity.HrStaffProfile;
import com.hospital.entity.User;
import com.hospital.enums.HrLeaveRequestStatus;
import com.hospital.enums.HrShiftAssignmentStatus;
import com.hospital.enums.NotificationType;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ConflictException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.FacilityRepository;
import com.hospital.repository.HrCredentialRepository;
import com.hospital.repository.HrLeaveRequestRepository;
import com.hospital.repository.HrShiftAssignmentRepository;
import com.hospital.repository.HrShiftTemplateRepository;
import com.hospital.repository.HrStaffProfileRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HrService {

    private final HrStaffProfileRepository hrStaffProfileRepository;
    private final HrCredentialRepository hrCredentialRepository;
    private final HrShiftTemplateRepository hrShiftTemplateRepository;
    private final HrShiftAssignmentRepository hrShiftAssignmentRepository;
    private final HrLeaveRequestRepository hrLeaveRequestRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final FacilityRepository facilityRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public HrDashboardDTO getDashboard() {
        LocalDate today = LocalDate.now();
        return HrDashboardDTO.builder()
                .staffProfiles(hrStaffProfileRepository.count())
                .expiringCredentials(hrCredentialRepository.countByExpiryDateLessThanEqual(today.plusDays(30)))
                .shiftsThisWeek(hrShiftAssignmentRepository.countByShiftDateBetween(today, today.plusDays(7)))
                .swapRequests(hrShiftAssignmentRepository.countByStatus(HrShiftAssignmentStatus.SWAP_REQUESTED))
                .leavePending(hrLeaveRequestRepository.countByStatus(HrLeaveRequestStatus.REQUESTED))
                .build();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listStaffProfiles() {
        return hrStaffProfileRepository.findAllByOrderByFullNameAsc().stream().map(this::toStaffMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createStaffProfile(HrStaffProfileRequest request) {
        HrStaffProfile staffProfile = hrStaffProfileRepository.save(HrStaffProfile.builder()
                .user(request.getUserId() != null ? findUser(request.getUserId()) : null)
                .department(findDepartment(request.getDepartmentId()))
                .facility(findFacility(request.getFacilityId()))
                .fullName(request.getFullName().trim())
                .staffCode(request.getStaffCode().trim())
                .roleTitle(request.getRoleTitle().trim())
                .phone(trimToNull(request.getPhone()))
                .email(trimToNull(request.getEmail()))
                .skillsSummary(trimToNull(request.getSkillsSummary()))
                .trainingSummary(trimToNull(request.getTrainingSummary()))
                .build());
        auditLogService.logAction("CREATE_STAFF_PROFILE", "HrStaffProfile", staffProfile.getId(),
                "Created staff profile " + staffProfile.getStaffCode());
        return toStaffMap(staffProfile);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listCredentials() {
        return hrCredentialRepository.findAllByOrderByExpiryDateAsc().stream().map(this::toCredentialMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createCredential(HrCredentialRequest request) {
        HrCredential credential = hrCredentialRepository.save(HrCredential.builder()
                .staffProfile(findStaff(request.getStaffProfileId()))
                .credentialType(request.getCredentialType().trim())
                .credentialNumber(request.getCredentialNumber().trim())
                .issuingAuthority(trimToNull(request.getIssuingAuthority()))
                .issuedAt(request.getIssuedAt())
                .expiryDate(request.getExpiryDate())
                .notes(trimToNull(request.getNotes()))
                .build());
        auditLogService.logAction("CREATE_CREDENTIAL", "HrCredential", credential.getId(),
                "Created credential " + credential.getCredentialType());
        return toCredentialMap(credential);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listShiftTemplates() {
        return hrShiftTemplateRepository.findAllByOrderByNameAsc().stream().map(this::toShiftTemplateMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createShiftTemplate(HrShiftTemplateRequest request) {
        HrShiftTemplate shiftTemplate = hrShiftTemplateRepository.save(HrShiftTemplate.builder()
                .department(findDepartment(request.getDepartmentId()))
                .facility(findFacility(request.getFacilityId()))
                .name(request.getName().trim())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build());
        auditLogService.logAction("CREATE_SHIFT_TEMPLATE", "HrShiftTemplate", shiftTemplate.getId(),
                "Created shift template " + shiftTemplate.getName());
        return toShiftTemplateMap(shiftTemplate);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listShiftAssignments() {
        return hrShiftAssignmentRepository.findAllByOrderByShiftDateAscCreatedAtDesc().stream().map(this::toShiftAssignmentMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createShiftAssignment(Long actorUserId, HrShiftAssignmentRequest request) {
        HrStaffProfile staffProfile = findStaff(request.getStaffProfileId());
        validateCredentialsForShift(staffProfile, request.getShiftDate());

        HrShiftAssignment assignment = hrShiftAssignmentRepository.save(HrShiftAssignment.builder()
                .staffProfile(staffProfile)
                .shiftTemplate(hrShiftTemplateRepository.findById(request.getShiftTemplateId())
                        .orElseThrow(() -> new NotFoundException("Shift template not found")))
                .assignedBy(findUser(actorUserId))
                .shiftDate(request.getShiftDate())
                .status(HrShiftAssignmentStatus.PLANNED)
                .notes(trimToNull(request.getNotes()))
                .build());
        auditLogService.logAction("CREATE_SHIFT_ASSIGNMENT", "HrShiftAssignment", assignment.getId(),
                "Assigned shift to " + staffProfile.getFullName());
        return toShiftAssignmentMap(assignment);
    }

    @Transactional
    public Map<String, Object> updateShiftAssignmentStatus(Long assignmentId, String actorEmail, HrShiftStatusUpdateRequest request) {
        HrShiftAssignment assignment = hrShiftAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Shift assignment not found"));
        HrShiftAssignmentStatus nextStatus = HrShiftAssignmentStatus.valueOf(request.getStatus().trim().toUpperCase());
        assignment.setStatus(nextStatus);
        assignment.setNotes(trimToNull(request.getNotes()));
        assignment = hrShiftAssignmentRepository.save(assignment);
        auditLogService.logAction("UPDATE_SHIFT_ASSIGNMENT", "HrShiftAssignment", assignment.getId(),
                "User " + actorEmail + " changed shift assignment to " + nextStatus);
        return toShiftAssignmentMap(assignment);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listLeaveRequests() {
        return hrLeaveRequestRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toLeaveRequestMap).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createLeaveRequest(HrLeaveRequestCreateRequest request) {
        HrLeaveRequest leaveRequest = hrLeaveRequestRepository.save(HrLeaveRequest.builder()
                .staffProfile(findStaff(request.getStaffProfileId()))
                .leaveType(request.getLeaveType().trim())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(HrLeaveRequestStatus.REQUESTED)
                .reason(request.getReason().trim())
                .build());
        auditLogService.logAction("CREATE_LEAVE_REQUEST", "HrLeaveRequest", leaveRequest.getId(),
                "Created leave request for " + leaveRequest.getStaffProfile().getFullName());
        return toLeaveRequestMap(leaveRequest);
    }

    @Transactional
    public Map<String, Object> updateLeaveRequestStatus(Long leaveRequestId,
                                                        Long actorUserId,
                                                        String actorEmail,
                                                        HrLeaveStatusUpdateRequest request) {
        HrLeaveRequest leaveRequest = hrLeaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new NotFoundException("Leave request not found"));
        HrLeaveRequestStatus nextStatus = HrLeaveRequestStatus.valueOf(request.getStatus().trim().toUpperCase());
        leaveRequest.setStatus(nextStatus);
        leaveRequest.setReviewedBy(findUser(actorUserId));
        leaveRequest.setReviewedAt(java.time.LocalDateTime.now());
        leaveRequest.setReviewNotes(trimToNull(request.getReviewNotes()));
        leaveRequest = hrLeaveRequestRepository.save(leaveRequest);
        auditLogService.logAction("UPDATE_LEAVE_REQUEST", "HrLeaveRequest", leaveRequest.getId(),
                "User " + actorEmail + " changed leave request to " + nextStatus);
        if (leaveRequest.getStaffProfile().getUser() != null) {
            notificationService.createNotification(
                    leaveRequest.getStaffProfile().getUser().getId(),
                    NotificationType.SYSTEM_ALERT,
                    "Leave request updated",
                    "Your leave request is now " + nextStatus.name().toLowerCase() + ".",
                    leaveRequest.getId(),
                    "HR_LEAVE");
        }
        return toLeaveRequestMap(leaveRequest);
    }

    private void validateCredentialsForShift(HrStaffProfile staffProfile, LocalDate shiftDate) {
        boolean hasExpiredCredential = hrCredentialRepository.findByStaffProfileId(staffProfile.getId()).stream()
                .anyMatch(credential -> credential.getExpiryDate().isBefore(shiftDate));
        if (hasExpiredCredential) {
            throw new ConflictException("Staff member has expired credentials and cannot be scheduled");
        }
    }

    private HrStaffProfile findStaff(Long staffProfileId) {
        return hrStaffProfileRepository.findById(staffProfileId)
                .orElseThrow(() -> new NotFoundException("Staff profile not found"));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private Department findDepartment(Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new NotFoundException("Department not found"));
    }

    private Facility findFacility(Long facilityId) {
        if (facilityId == null) {
            return null;
        }
        return facilityRepository.findById(facilityId)
                .orElseThrow(() -> new NotFoundException("Facility not found"));
    }

    private Map<String, Object> toStaffMap(HrStaffProfile staffProfile) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", staffProfile.getId());
        result.put("fullName", staffProfile.getFullName());
        result.put("staffCode", staffProfile.getStaffCode());
        result.put("roleTitle", staffProfile.getRoleTitle());
        result.put("phone", staffProfile.getPhone());
        result.put("email", staffProfile.getEmail());
        result.put("departmentName", staffProfile.getDepartment() != null ? staffProfile.getDepartment().getName() : null);
        result.put("facilityName", staffProfile.getFacility() != null ? staffProfile.getFacility().getName() : null);
        result.put("skillsSummary", staffProfile.getSkillsSummary());
        result.put("trainingSummary", staffProfile.getTrainingSummary());
        return result;
    }

    private Map<String, Object> toCredentialMap(HrCredential credential) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", credential.getId());
        result.put("staffProfileId", credential.getStaffProfile().getId());
        result.put("staffName", credential.getStaffProfile().getFullName());
        result.put("credentialType", credential.getCredentialType());
        result.put("credentialNumber", credential.getCredentialNumber());
        result.put("issuingAuthority", credential.getIssuingAuthority());
        result.put("issuedAt", credential.getIssuedAt());
        result.put("expiryDate", credential.getExpiryDate());
        result.put("status", credential.getExpiryDate().isBefore(LocalDate.now()) ? "EXPIRED"
                : credential.getExpiryDate().isBefore(LocalDate.now().plusDays(30)) ? "EXPIRING_SOON" : "ACTIVE");
        result.put("notes", credential.getNotes());
        return result;
    }

    private Map<String, Object> toShiftTemplateMap(HrShiftTemplate shiftTemplate) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", shiftTemplate.getId());
        result.put("name", shiftTemplate.getName());
        result.put("departmentName", shiftTemplate.getDepartment() != null ? shiftTemplate.getDepartment().getName() : null);
        result.put("facilityName", shiftTemplate.getFacility() != null ? shiftTemplate.getFacility().getName() : null);
        result.put("startTime", shiftTemplate.getStartTime());
        result.put("endTime", shiftTemplate.getEndTime());
        return result;
    }

    private Map<String, Object> toShiftAssignmentMap(HrShiftAssignment assignment) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", assignment.getId());
        result.put("staffName", assignment.getStaffProfile().getFullName());
        result.put("staffCode", assignment.getStaffProfile().getStaffCode());
        result.put("shiftName", assignment.getShiftTemplate().getName());
        result.put("shiftDate", assignment.getShiftDate());
        result.put("status", assignment.getStatus());
        result.put("notes", assignment.getNotes());
        result.put("assignedByEmail", assignment.getAssignedBy() != null ? assignment.getAssignedBy().getEmail() : null);
        return result;
    }

    private Map<String, Object> toLeaveRequestMap(HrLeaveRequest leaveRequest) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", leaveRequest.getId());
        result.put("staffName", leaveRequest.getStaffProfile().getFullName());
        result.put("staffCode", leaveRequest.getStaffProfile().getStaffCode());
        result.put("leaveType", leaveRequest.getLeaveType());
        result.put("startDate", leaveRequest.getStartDate());
        result.put("endDate", leaveRequest.getEndDate());
        result.put("status", leaveRequest.getStatus());
        result.put("reason", leaveRequest.getReason());
        result.put("reviewNotes", leaveRequest.getReviewNotes());
        result.put("reviewedByEmail", leaveRequest.getReviewedBy() != null ? leaveRequest.getReviewedBy().getEmail() : null);
        result.put("reviewedAt", leaveRequest.getReviewedAt());
        result.put("createdAt", leaveRequest.getCreatedAt());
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
