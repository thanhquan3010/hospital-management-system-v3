package com.hospital.service;

import com.hospital.dto.InsClaimCreateRequest;
import com.hospital.dto.InsClaimDenialRequest;
import com.hospital.dto.InsEligibilityCheckRequest;
import com.hospital.dto.InsPayerRequest;
import com.hospital.dto.InsPolicyRequest;
import com.hospital.dto.InsPriorAuthorizationRequest;
import com.hospital.dto.InsStatusUpdateRequest;
import com.hospital.dto.InsuranceDashboardDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.InsClaim;
import com.hospital.entity.InsClaimDenial;
import com.hospital.entity.InsClaimLine;
import com.hospital.entity.InsEligibilityCheck;
import com.hospital.entity.InsPayer;
import com.hospital.entity.InsPolicy;
import com.hospital.entity.InsPriorAuthorization;
import com.hospital.entity.Invoice;
import com.hospital.entity.InvoiceItem;
import com.hospital.entity.PatientProfile;
import com.hospital.entity.Prescription;
import com.hospital.entity.User;
import com.hospital.enums.InsClaimDenialStatus;
import com.hospital.enums.InsClaimStatus;
import com.hospital.enums.InsEligibilityStatus;
import com.hospital.enums.InsPriorAuthorizationStatus;
import com.hospital.enums.NotificationType;
import com.hospital.enums.Role;
import com.hospital.enums.InvoiceStatus;
import com.hospital.exception.BadRequestException;
import com.hospital.exception.ConflictException;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.InsClaimDenialRepository;
import com.hospital.repository.InsClaimRepository;
import com.hospital.repository.InsEligibilityCheckRepository;
import com.hospital.repository.InsPayerRepository;
import com.hospital.repository.InsPolicyRepository;
import com.hospital.repository.InsPriorAuthorizationRepository;
import com.hospital.repository.InvoiceRepository;
import com.hospital.repository.PatientProfileRepository;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InsuranceService {

    private final InsPayerRepository insPayerRepository;
    private final InsPolicyRepository insPolicyRepository;
    private final InsEligibilityCheckRepository insEligibilityCheckRepository;
    private final InsPriorAuthorizationRepository insPriorAuthorizationRepository;
    private final InsClaimRepository insClaimRepository;
    private final InsClaimDenialRepository insClaimDenialRepository;
    private final PatientProfileRepository patientProfileRepository;
    private final AppointmentRepository appointmentRepository;
    private final InvoiceRepository invoiceRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public InsuranceDashboardDTO getDashboard() {
        return InsuranceDashboardDTO.builder()
                .payers(insPayerRepository.count())
                .activePolicies(insPolicyRepository.findAll().stream().filter(InsPolicy::getActive).count())
                .eligibilityChecks(insEligibilityCheckRepository.count())
                .pendingPriorAuths(insPriorAuthorizationRepository.countByStatus(InsPriorAuthorizationStatus.REQUESTED)
                        + insPriorAuthorizationRepository.countByStatus(InsPriorAuthorizationStatus.SUBMITTED))
                .approvedPriorAuths(insPriorAuthorizationRepository.countByStatus(InsPriorAuthorizationStatus.APPROVED))
                .readyClaims(insClaimRepository.countByStatus(InsClaimStatus.READY_TO_SUBMIT))
                .submittedClaims(insClaimRepository.countByStatus(InsClaimStatus.SUBMITTED))
                .openDenials(insClaimDenialRepository.countByStatus(InsClaimDenialStatus.OPEN)
                        + insClaimDenialRepository.countByStatus(InsClaimDenialStatus.IN_PROGRESS))
                .build();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listPayers() {
        return insPayerRepository.findAllByOrderByNameAsc().stream()
                .map(this::toPayerMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createPayer(InsPayerRequest request) {
        InsPayer payer = insPayerRepository.save(InsPayer.builder()
                .name(request.getName().trim())
                .payerCode(request.getPayerCode().trim())
                .contactPhone(trimToNull(request.getContactPhone()))
                .contactEmail(trimToNull(request.getContactEmail()))
                .build());

        auditLogService.logAction("CREATE_PAYER", "InsPayer", payer.getId(), "Created payer " + payer.getName());
        return toPayerMap(payer);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listPolicies() {
        return insPolicyRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toPolicyMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createPolicy(InsPolicyRequest request) {
        if (request.getCoverageEnd().isBefore(request.getCoverageStart())) {
            throw new BadRequestException("Coverage end must be on or after the coverage start date");
        }

        PatientProfile patientProfile = patientProfileRepository.findById(request.getPatientProfileId())
                .orElseThrow(() -> new NotFoundException("Patient profile not found"));
        InsPayer payer = insPayerRepository.findById(request.getPayerId())
                .orElseThrow(() -> new NotFoundException("Payer not found"));

        InsPolicy policy = insPolicyRepository.save(InsPolicy.builder()
                .patientProfile(patientProfile)
                .payer(payer)
                .policyNumber(request.getPolicyNumber().trim())
                .memberNumber(request.getMemberNumber().trim())
                .planName(request.getPlanName().trim())
                .coverageStart(request.getCoverageStart())
                .coverageEnd(request.getCoverageEnd())
                .active(request.getActive() == null || request.getActive())
                .build());

        auditLogService.logAction("CREATE_POLICY", "InsPolicy", policy.getId(),
                "Created insurance policy " + policy.getPolicyNumber() + " for patient " + patientProfile.getFullName());
        return toPolicyMap(policy);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listEligibilityChecks() {
        return insEligibilityCheckRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toEligibilityMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createEligibilityCheck(Long actorUserId, String actorEmail, InsEligibilityCheckRequest request) {
        InsPolicy policy = findPolicy(request.getPolicyId());
        User actor = findUser(actorUserId);
        Appointment appointment = findAppointment(request.getAppointmentId());
        Invoice invoice = findInvoice(request.getInvoiceId());

        InsEligibilityCheck check = insEligibilityCheckRepository.save(InsEligibilityCheck.builder()
                .policy(policy)
                .appointment(appointment)
                .invoice(invoice)
                .checkedBy(actor)
                .status(resolveEligibilityStatus(policy))
                .responseSummary(request.getResponseSummary().trim())
                .checkedAt(LocalDateTime.now())
                .build());

        auditLogService.logAction("CHECK_ELIGIBILITY", "InsEligibilityCheck", check.getId(),
                "User " + actorEmail + " checked coverage for policy " + policy.getPolicyNumber());

        return toEligibilityMap(check);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listPriorAuthorizations() {
        return insPriorAuthorizationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toPriorAuthorizationMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createPriorAuthorization(Long actorUserId,
                                                        String actorEmail,
                                                        InsPriorAuthorizationRequest request) {
        User actor = findUser(actorUserId);
        PatientProfile patientProfile = patientProfileRepository.findById(request.getPatientProfileId())
                .orElseThrow(() -> new NotFoundException("Patient profile not found"));
        InsPolicy policy = request.getPolicyId() != null ? findPolicy(request.getPolicyId()) : null;
        Appointment appointment = findAppointment(request.getAppointmentId());
        Prescription prescription = findPrescription(request.getPrescriptionId());
        Invoice invoice = findInvoice(request.getInvoiceId());

        InsPriorAuthorization priorAuthorization = insPriorAuthorizationRepository.save(InsPriorAuthorization.builder()
                .patientProfile(patientProfile)
                .policy(policy)
                .appointment(appointment)
                .prescription(prescription)
                .invoice(invoice)
                .requestedBy(actor)
                .status(InsPriorAuthorizationStatus.REQUESTED)
                .requestedService(request.getRequestedService().trim())
                .serviceType(request.getServiceType().trim())
                .justification(request.getJustification().trim())
                .notes(trimToNull(request.getNotes()))
                .build());

        auditLogService.logAction("CREATE_PRIOR_AUTH", "InsPriorAuthorization", priorAuthorization.getId(),
                "User " + actorEmail + " opened prior auth for " + request.getRequestedService().trim());
        notifyOperationalUsers("Prior auth requested",
                "Prior authorization " + priorAuthorization.getId() + " is awaiting submission.");
        return toPriorAuthorizationMap(priorAuthorization);
    }

    @Transactional
    public Map<String, Object> updatePriorAuthorizationStatus(Long priorAuthorizationId,
                                                              Long actorUserId,
                                                              String actorEmail,
                                                              InsStatusUpdateRequest request) {
        if (request.getStatus() == null) {
            throw new BadRequestException("Status is required");
        }

        InsPriorAuthorization priorAuthorization = insPriorAuthorizationRepository.findById(priorAuthorizationId)
                .orElseThrow(() -> new NotFoundException("Prior authorization not found"));
        User actor = findUser(actorUserId);
        InsPriorAuthorizationStatus nextStatus = parsePriorAuthStatus(request.getStatus());

        validatePriorAuthTransition(priorAuthorization.getStatus(), nextStatus);

        priorAuthorization.setStatus(nextStatus);
        priorAuthorization.setReviewedBy(actor);
        priorAuthorization.setNotes(trimToNull(request.getNotes()));

        LocalDateTime now = LocalDateTime.now();
        if (nextStatus == InsPriorAuthorizationStatus.SUBMITTED) {
            priorAuthorization.setSubmittedAt(now);
        }
        if (nextStatus == InsPriorAuthorizationStatus.APPROVED
                || nextStatus == InsPriorAuthorizationStatus.DENIED
                || nextStatus == InsPriorAuthorizationStatus.EXPIRED) {
            priorAuthorization.setDecisionAt(now);
        }
        if (request.getExpiresAt() != null) {
            priorAuthorization.setExpiresAt(request.getExpiresAt());
        }

        priorAuthorization = insPriorAuthorizationRepository.save(priorAuthorization);

        auditLogService.logAction("UPDATE_PRIOR_AUTH_STATUS", "InsPriorAuthorization", priorAuthorization.getId(),
                "User " + actorEmail + " changed prior auth to " + nextStatus);

        if (nextStatus == InsPriorAuthorizationStatus.APPROVED || nextStatus == InsPriorAuthorizationStatus.DENIED) {
            notifyOperationalUsers("Prior auth " + nextStatus.name().toLowerCase(),
                    "Prior authorization " + priorAuthorization.getId()
                            + " is now " + nextStatus.name().toLowerCase() + ".");
        }

        return toPriorAuthorizationMap(priorAuthorization);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listClaims() {
        return insClaimRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toClaimMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createClaim(Long actorUserId, String actorEmail, InsClaimCreateRequest request) {
        User actor = findUser(actorUserId);
        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new NotFoundException("Invoice not found"));
        InsPolicy policy = findPolicy(request.getPolicyId());

        if (!invoice.getPatientProfile().getId().equals(policy.getPatientProfile().getId())) {
            throw new ConflictException("Claim policy does not belong to the invoice patient");
        }

        List<String> scrubIssues = scrubInvoice(invoice, policy);
        String scrubSummary = scrubIssues.isEmpty()
                ? "Scrub passed: claim is ready to submit."
                : String.join(" | ", scrubIssues);

        InsClaim claim = InsClaim.builder()
                .invoice(invoice)
                .policy(policy)
                .createdBy(actor)
                .claimNumber(buildClaimNumber(invoice.getId()))
                .status(scrubIssues.isEmpty() ? InsClaimStatus.READY_TO_SUBMIT : InsClaimStatus.SCRUB_FAILED)
                .totalAmount(invoice.getTotalAmount())
                .scrubSummary(scrubSummary)
                .notes(trimToNull(request.getNotes()))
                .lines(new ArrayList<>())
                .build();

        for (InvoiceItem item : invoice.getItems()) {
            String lineIssue = item.getAmount().compareTo(BigDecimal.ZERO) <= 0 ? "Line amount must be positive" : null;
            InsClaimLine line = InsClaimLine.builder()
                    .claim(claim)
                    .invoiceItem(item)
                    .description(item.getDescription())
                    .quantity(item.getQuantity())
                    .amount(item.getAmount())
                    .scrubPassed(lineIssue == null)
                    .scrubIssues(lineIssue)
                    .build();
            claim.getLines().add(line);
        }

        claim = insClaimRepository.save(claim);

        auditLogService.logAction("CREATE_CLAIM", "InsClaim", claim.getId(),
                "User " + actorEmail + " created claim " + claim.getClaimNumber());
        return toClaimMap(claim);
    }

    @Transactional
    public Map<String, Object> submitClaim(Long claimId, String actorEmail) {
        InsClaim claim = insClaimRepository.findById(claimId)
                .orElseThrow(() -> new NotFoundException("Claim not found"));

        if (claim.getStatus() != InsClaimStatus.READY_TO_SUBMIT) {
            throw new ConflictException("Only claims that pass scrubbing can be submitted");
        }

        claim.setStatus(InsClaimStatus.SUBMITTED);
        claim.setSubmittedAt(LocalDateTime.now());
        claim = insClaimRepository.save(claim);

        auditLogService.logAction("SUBMIT_CLAIM", "InsClaim", claim.getId(),
                "User " + actorEmail + " submitted claim " + claim.getClaimNumber());
        return toClaimMap(claim);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> listDenials() {
        return insClaimDenialRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toDenialMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createDenial(Long claimId, Long actorUserId, String actorEmail, InsClaimDenialRequest request) {
        User actor = findUser(actorUserId);
        InsClaim claim = insClaimRepository.findById(claimId)
                .orElseThrow(() -> new NotFoundException("Claim not found"));

        claim.setStatus(InsClaimStatus.DENIED);
        insClaimRepository.save(claim);

        InsClaimDenial denial = insClaimDenialRepository.save(InsClaimDenial.builder()
                .claim(claim)
                .owner(actor)
                .status(InsClaimDenialStatus.OPEN)
                .reasonCode(request.getReasonCode().trim())
                .reasonSummary(request.getReasonSummary().trim())
                .followUpNotes(trimToNull(request.getNotes()))
                .dueAt(request.getDueAt())
                .build());

        auditLogService.logAction("CREATE_DENIAL", "InsClaimDenial", denial.getId(),
                "User " + actorEmail + " recorded denial for claim " + claim.getClaimNumber());
        notifyOperationalUsers("Claim denied",
                "Claim " + claim.getClaimNumber() + " has been denied and needs follow-up.");
        return toDenialMap(denial);
    }

    @Transactional
    public Map<String, Object> updateDenialStatus(Long denialId, String actorEmail, InsStatusUpdateRequest request) {
        if (request.getStatus() == null) {
            throw new BadRequestException("Status is required");
        }

        InsClaimDenial denial = insClaimDenialRepository.findById(denialId)
                .orElseThrow(() -> new NotFoundException("Claim denial not found"));
        InsClaimDenialStatus nextStatus = InsClaimDenialStatus.valueOf(request.getStatus().trim().toUpperCase());

        denial.setStatus(nextStatus);
        denial.setFollowUpNotes(trimToNull(request.getNotes()));
        if (nextStatus == InsClaimDenialStatus.CLOSED) {
            denial.setResolvedAt(LocalDateTime.now());
            denial.getClaim().setStatus(InsClaimStatus.RESOLVED);
            denial.getClaim().setResolvedAt(LocalDateTime.now());
            insClaimRepository.save(denial.getClaim());
        } else if (nextStatus == InsClaimDenialStatus.RESUBMITTED) {
            denial.getClaim().setStatus(InsClaimStatus.SUBMITTED);
            denial.getClaim().setSubmittedAt(LocalDateTime.now());
            insClaimRepository.save(denial.getClaim());
        }

        denial = insClaimDenialRepository.save(denial);

        auditLogService.logAction("UPDATE_DENIAL_STATUS", "InsClaimDenial", denial.getId(),
                "User " + actorEmail + " changed denial status to " + nextStatus);
        return toDenialMap(denial);
    }

    private InsPolicy findPolicy(Long policyId) {
        return insPolicyRepository.findById(policyId)
                .orElseThrow(() -> new NotFoundException("Insurance policy not found"));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private Appointment findAppointment(Long appointmentId) {
        if (appointmentId == null) {
            return null;
        }
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("Appointment not found"));
    }

    private Invoice findInvoice(Long invoiceId) {
        if (invoiceId == null) {
            return null;
        }
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new NotFoundException("Invoice not found"));
    }

    private Prescription findPrescription(Long prescriptionId) {
        if (prescriptionId == null) {
            return null;
        }
        return prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new NotFoundException("Prescription not found"));
    }

    private InsEligibilityStatus resolveEligibilityStatus(InsPolicy policy) {
        LocalDate today = LocalDate.now();
        if (!policy.getActive() || policy.getCoverageEnd().isBefore(today)) {
            return InsEligibilityStatus.INELIGIBLE;
        }
        if (policy.getCoverageStart().isAfter(today)) {
            return InsEligibilityStatus.REQUIRES_REVIEW;
        }
        return InsEligibilityStatus.ELIGIBLE;
    }

    private void validatePriorAuthTransition(InsPriorAuthorizationStatus currentStatus,
                                             InsPriorAuthorizationStatus nextStatus) {
        if (currentStatus == nextStatus) {
            throw new BadRequestException("Prior authorization is already in status " + nextStatus);
        }

        boolean allowed = switch (currentStatus) {
            case REQUESTED -> nextStatus == InsPriorAuthorizationStatus.SUBMITTED
                    || nextStatus == InsPriorAuthorizationStatus.APPROVED
                    || nextStatus == InsPriorAuthorizationStatus.DENIED;
            case SUBMITTED -> nextStatus == InsPriorAuthorizationStatus.APPROVED
                    || nextStatus == InsPriorAuthorizationStatus.DENIED
                    || nextStatus == InsPriorAuthorizationStatus.EXPIRED;
            case APPROVED -> nextStatus == InsPriorAuthorizationStatus.EXPIRED;
            case DENIED, EXPIRED -> false;
        };

        if (!allowed) {
            throw new BadRequestException("Cannot change prior auth from " + currentStatus + " to " + nextStatus);
        }
    }

    private InsPriorAuthorizationStatus parsePriorAuthStatus(String value) {
        try {
            return InsPriorAuthorizationStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Unsupported prior authorization status: " + value);
        }
    }

    private List<String> scrubInvoice(Invoice invoice, InsPolicy policy) {
        List<String> issues = new ArrayList<>();
        LocalDate today = LocalDate.now();

        if (invoice.getItems().isEmpty()) {
            issues.add("Invoice has no billable lines");
        }
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            issues.add("Cancelled invoices cannot be claimed");
        }
        if (invoice.getTotalAmount() == null || invoice.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            issues.add("Total amount must be positive");
        }
        if (!policy.getActive() || policy.getCoverageEnd().isBefore(today)) {
            issues.add("Policy is inactive or expired");
        }
        if (policy.getCoverageStart().isAfter(today)) {
            issues.add("Policy coverage has not started yet");
        }

        return issues;
    }

    private String buildClaimNumber(Long invoiceId) {
        return "CLM-" + invoiceId + "-" + System.currentTimeMillis();
    }

    private void notifyOperationalUsers(String title, String message) {
        List<User> recipients = userRepository.findByRoleIn(Arrays.asList(Role.ADMIN, Role.STAFF));
        for (User recipient : recipients) {
            notificationService.createNotification(
                    recipient.getId(),
                    NotificationType.SYSTEM_ALERT,
                    title,
                    message,
                    null,
                    "INSURANCE");
        }
    }

    private Map<String, Object> toPayerMap(InsPayer payer) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", payer.getId());
        result.put("name", payer.getName());
        result.put("payerCode", payer.getPayerCode());
        result.put("contactPhone", payer.getContactPhone());
        result.put("contactEmail", payer.getContactEmail());
        result.put("isActive", payer.getIsActive());
        result.put("createdAt", payer.getCreatedAt());
        return result;
    }

    private Map<String, Object> toPolicyMap(InsPolicy policy) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", policy.getId());
        result.put("patientProfileId", policy.getPatientProfile().getId());
        result.put("patientName", policy.getPatientProfile().getFullName());
        result.put("payerId", policy.getPayer().getId());
        result.put("payerName", policy.getPayer().getName());
        result.put("policyNumber", policy.getPolicyNumber());
        result.put("memberNumber", policy.getMemberNumber());
        result.put("planName", policy.getPlanName());
        result.put("coverageStart", policy.getCoverageStart());
        result.put("coverageEnd", policy.getCoverageEnd());
        result.put("active", policy.getActive());
        result.put("createdAt", policy.getCreatedAt());
        return result;
    }

    private Map<String, Object> toEligibilityMap(InsEligibilityCheck check) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", check.getId());
        result.put("policyId", check.getPolicy().getId());
        result.put("policyNumber", check.getPolicy().getPolicyNumber());
        result.put("patientName", check.getPolicy().getPatientProfile().getFullName());
        result.put("payerName", check.getPolicy().getPayer().getName());
        result.put("status", check.getStatus());
        result.put("responseSummary", check.getResponseSummary());
        result.put("appointmentId", check.getAppointment() != null ? check.getAppointment().getId() : null);
        result.put("appointmentBookingCode", check.getAppointment() != null ? check.getAppointment().getBookingCode() : null);
        result.put("invoiceId", check.getInvoice() != null ? check.getInvoice().getId() : null);
        result.put("invoiceNumber", check.getInvoice() != null ? check.getInvoice().getInvoiceNumber() : null);
        result.put("checkedByEmail", check.getCheckedBy() != null ? check.getCheckedBy().getEmail() : null);
        result.put("checkedAt", check.getCheckedAt());
        result.put("createdAt", check.getCreatedAt());
        return result;
    }

    private Map<String, Object> toPriorAuthorizationMap(InsPriorAuthorization priorAuthorization) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", priorAuthorization.getId());
        result.put("patientProfileId", priorAuthorization.getPatientProfile().getId());
        result.put("patientName", priorAuthorization.getPatientProfile().getFullName());
        result.put("policyId", priorAuthorization.getPolicy() != null ? priorAuthorization.getPolicy().getId() : null);
        result.put("policyNumber", priorAuthorization.getPolicy() != null ? priorAuthorization.getPolicy().getPolicyNumber() : null);
        result.put("requestedService", priorAuthorization.getRequestedService());
        result.put("serviceType", priorAuthorization.getServiceType());
        result.put("status", priorAuthorization.getStatus());
        result.put("justification", priorAuthorization.getJustification());
        result.put("notes", priorAuthorization.getNotes());
        result.put("appointmentBookingCode", priorAuthorization.getAppointment() != null ? priorAuthorization.getAppointment().getBookingCode() : null);
        result.put("prescriptionId", priorAuthorization.getPrescription() != null ? priorAuthorization.getPrescription().getId() : null);
        result.put("invoiceNumber", priorAuthorization.getInvoice() != null ? priorAuthorization.getInvoice().getInvoiceNumber() : null);
        result.put("requestedByEmail", priorAuthorization.getRequestedBy() != null ? priorAuthorization.getRequestedBy().getEmail() : null);
        result.put("reviewedByEmail", priorAuthorization.getReviewedBy() != null ? priorAuthorization.getReviewedBy().getEmail() : null);
        result.put("submittedAt", priorAuthorization.getSubmittedAt());
        result.put("decisionAt", priorAuthorization.getDecisionAt());
        result.put("expiresAt", priorAuthorization.getExpiresAt());
        result.put("createdAt", priorAuthorization.getCreatedAt());
        return result;
    }

    private Map<String, Object> toClaimMap(InsClaim claim) {
        Map<String, Object> result = new LinkedHashMap<>();
        Invoice invoice = claim.getInvoice();
        InsPolicy policy = claim.getPolicy();
        result.put("id", claim.getId());
        result.put("claimNumber", claim.getClaimNumber());
        result.put("invoiceId", invoice != null ? invoice.getId() : null);
        result.put("invoiceNumber", invoice != null ? invoice.getInvoiceNumber() : null);
        result.put("patientName", invoice != null ? invoice.getPatientProfile().getFullName() : null);
        result.put("policyId", policy != null ? policy.getId() : null);
        result.put("policyNumber", policy != null ? policy.getPolicyNumber() : null);
        result.put("payerName", policy != null && policy.getPayer() != null ? policy.getPayer().getName() : null);
        result.put("status", claim.getStatus());
        result.put("totalAmount", claim.getTotalAmount());
        result.put("scrubSummary", claim.getScrubSummary());
        result.put("notes", claim.getNotes());
        result.put("createdByEmail", claim.getCreatedBy() != null ? claim.getCreatedBy().getEmail() : null);
        result.put("submittedAt", claim.getSubmittedAt());
        result.put("resolvedAt", claim.getResolvedAt());
        result.put("createdAt", claim.getCreatedAt());
        result.put("lines", claim.getLines().stream().map(line -> {
            Map<String, Object> lineMap = new LinkedHashMap<>();
            lineMap.put("id", line.getId());
            lineMap.put("description", line.getDescription());
            lineMap.put("quantity", line.getQuantity());
            lineMap.put("amount", line.getAmount());
            lineMap.put("scrubPassed", line.getScrubPassed());
            lineMap.put("scrubIssues", line.getScrubIssues());
            return lineMap;
        }).collect(Collectors.toList()));
        return result;
    }

    private Map<String, Object> toDenialMap(InsClaimDenial denial) {
        Map<String, Object> result = new LinkedHashMap<>();
        Invoice invoice = denial.getClaim().getInvoice();
        InsPolicy policy = denial.getClaim().getPolicy();
        result.put("id", denial.getId());
        result.put("claimId", denial.getClaim().getId());
        result.put("claimNumber", denial.getClaim().getClaimNumber());
        result.put("patientName", invoice != null ? invoice.getPatientProfile().getFullName() : null);
        result.put("payerName", policy != null && policy.getPayer() != null ? policy.getPayer().getName() : null);
        result.put("status", denial.getStatus());
        result.put("reasonCode", denial.getReasonCode());
        result.put("reasonSummary", denial.getReasonSummary());
        result.put("followUpNotes", denial.getFollowUpNotes());
        result.put("dueAt", denial.getDueAt());
        result.put("ownerEmail", denial.getOwner() != null ? denial.getOwner().getEmail() : null);
        result.put("createdAt", denial.getCreatedAt());
        result.put("resolvedAt", denial.getResolvedAt());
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
