package com.hospital.service;

import com.hospital.dto.ReferenceDocumentLinkDTO;
import com.hospital.dto.ReferenceDocumentLinkRequest;
import com.hospital.dto.ReferenceOptionDTO;
import com.hospital.entity.FileMetadata;
import com.hospital.entity.RefDocumentLink;
import com.hospital.entity.User;
import com.hospital.exception.NotFoundException;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.FacilityRepository;
import com.hospital.repository.FileMetadataRepository;
import com.hospital.repository.HrStaffProfileRepository;
import com.hospital.repository.InsPayerRepository;
import com.hospital.repository.InvVendorRepository;
import com.hospital.repository.InvoiceRepository;
import com.hospital.repository.MedicationRepository;
import com.hospital.repository.PatientProfileRepository;
import com.hospital.repository.RefDocumentLinkRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReferenceDataService {

    private final PatientProfileRepository patientProfileRepository;
    private final InvoiceRepository invoiceRepository;
    private final FacilityRepository facilityRepository;
    private final DepartmentRepository departmentRepository;
    private final MedicationRepository medicationRepository;
    private final InsPayerRepository insPayerRepository;
    private final InvVendorRepository invVendorRepository;
    private final HrStaffProfileRepository hrStaffProfileRepository;
    private final FileMetadataRepository fileMetadataRepository;
    private final RefDocumentLinkRepository refDocumentLinkRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public List<ReferenceOptionDTO> listPatients() {
        return patientProfileRepository.findAll().stream()
                .map(patient -> ReferenceOptionDTO.builder()
                        .id(patient.getId())
                        .label(patient.getFullName())
                        .description(patient.getPhone())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReferenceOptionDTO> listInvoices() {
        return invoiceRepository.findAll().stream()
                .map(invoice -> ReferenceOptionDTO.builder()
                        .id(invoice.getId())
                        .label(invoice.getInvoiceNumber())
                        .description(invoice.getPatientProfile().getFullName())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReferenceOptionDTO> listFacilities() {
        return facilityRepository.findAll().stream()
                .map(facility -> ReferenceOptionDTO.builder()
                        .id(facility.getId())
                        .label(facility.getName())
                        .description(facility.getAddress())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReferenceOptionDTO> listDepartments() {
        return departmentRepository.findAll().stream()
                .map(department -> ReferenceOptionDTO.builder()
                        .id(department.getId())
                        .label(department.getName())
                        .description(department.getDescription())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReferenceOptionDTO> listMedications() {
        return medicationRepository.findByIsActiveTrue().stream()
                .map(medication -> ReferenceOptionDTO.builder()
                        .id(medication.getId())
                        .label(medication.getName())
                        .description(medication.getUnit())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReferenceOptionDTO> listPayers() {
        return insPayerRepository.findAllByOrderByNameAsc().stream()
                .map(payer -> ReferenceOptionDTO.builder()
                        .id(payer.getId())
                        .label(payer.getName())
                        .description(payer.getPayerCode())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReferenceOptionDTO> listVendors() {
        return invVendorRepository.findAllByOrderByNameAsc().stream()
                .map(vendor -> ReferenceOptionDTO.builder()
                        .id(vendor.getId())
                        .label(vendor.getName())
                        .description(vendor.getContactPhone())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReferenceOptionDTO> listStaff() {
        return hrStaffProfileRepository.findAllByOrderByFullNameAsc().stream()
                .map(staff -> ReferenceOptionDTO.builder()
                        .id(staff.getId())
                        .label(staff.getFullName())
                        .description(staff.getRoleTitle())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReferenceDocumentLinkDTO> listDocumentLinks(String domainType, Long domainEntityId) {
        return refDocumentLinkRepository.findByDomainTypeAndDomainEntityIdOrderByCreatedAtDesc(
                        domainType.trim().toUpperCase(),
                        domainEntityId)
                .stream()
                .map(this::toDocumentLinkDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReferenceDocumentLinkDTO createDocumentLink(Long actorUserId,
                                                       String actorEmail,
                                                       ReferenceDocumentLinkRequest request) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(request.getFileMetadataId())
                .orElseThrow(() -> new NotFoundException("File metadata not found"));
        User actor = userRepository.findById(actorUserId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        RefDocumentLink documentLink = refDocumentLinkRepository.save(RefDocumentLink.builder()
                .fileMetadata(fileMetadata)
                .linkedBy(actor)
                .domainType(request.getDomainType().trim().toUpperCase())
                .domainEntityId(request.getDomainEntityId())
                .label(request.getLabel())
                .build());

        auditLogService.logAction("LINK_DOCUMENT", "RefDocumentLink", documentLink.getId(),
                "User " + actorEmail + " linked " + fileMetadata.getOriginalName()
                        + " to " + documentLink.getDomainType() + "#" + documentLink.getDomainEntityId());

        return toDocumentLinkDto(documentLink);
    }

    private ReferenceDocumentLinkDTO toDocumentLinkDto(RefDocumentLink documentLink) {
        return ReferenceDocumentLinkDTO.builder()
                .id(documentLink.getId())
                .fileMetadataId(documentLink.getFileMetadata().getId())
                .originalName(documentLink.getFileMetadata().getOriginalName())
                .storedName(documentLink.getFileMetadata().getStoredName())
                .contentType(documentLink.getFileMetadata().getContentType())
                .url("/api/files/" + documentLink.getFileMetadata().getStoredName())
                .domainType(documentLink.getDomainType())
                .domainEntityId(documentLink.getDomainEntityId())
                .label(documentLink.getLabel())
                .linkedByEmail(documentLink.getLinkedBy() != null ? documentLink.getLinkedBy().getEmail() : null)
                .createdAt(documentLink.getCreatedAt())
                .build();
    }
}
