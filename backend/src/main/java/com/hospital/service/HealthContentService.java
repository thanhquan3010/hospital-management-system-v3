package com.hospital.service;

import com.hospital.dto.HealthContentDTO;
import com.hospital.dto.HealthContentRequest;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.HealthContent;
import com.hospital.enums.ContentCategory;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.HealthContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HealthContentService {

    private final HealthContentRepository contentRepository;
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public HealthContentDTO createContent(HealthContentRequest request, Long authorUserId) {
        Doctor author = doctorRepository.findByUserId(authorUserId)
                .orElseThrow(() -> new RuntimeException("Logged in user is not a doctor"));

        HealthContent content = HealthContent.builder()
                .title(request.getTitle())
                .summary(request.getSummary())
                .body(request.getBody())
                .category(request.getCategory())
                .tags(request.getTags())
                .author(author)
                .imageUrl(request.getImageUrl())
                .isPublished(false)
                .viewCount(0)
                .build();

        if (request.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));
            content.setDepartment(dept);
        }

        return toDTO(contentRepository.save(content));
    }

    public List<HealthContentDTO> getAllPublished() {
        return contentRepository.findByIsPublishedTrueOrderByCreatedAtDesc().stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<HealthContentDTO> getByCategory(ContentCategory category) {
        return contentRepository.findByCategoryAndIsPublishedTrueOrderByCreatedAtDesc(category).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<HealthContentDTO> getByDepartment(Long departmentId) {
        return contentRepository.findByDepartmentIdAndIsPublishedTrueOrderByCreatedAtDesc(departmentId).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public List<HealthContentDTO> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllPublished();
        }
        return contentRepository.searchByTitleOrTags(query).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional
    public HealthContentDTO getById(Long id) {
        HealthContent content = contentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Health content not found"));

        if (content.getIsPublished()) {
            content.setViewCount(content.getViewCount() + 1);
            content = contentRepository.save(content);
        }

        return toDTO(content);
    }

    @Transactional
    public HealthContentDTO updatePublishStatus(Long id, Boolean isPublished) {
        HealthContent content = contentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Health content not found"));

        content.setIsPublished(isPublished);
        return toDTO(contentRepository.save(content));
    }

    private HealthContentDTO toDTO(HealthContent content) {
        return HealthContentDTO.builder()
                .id(content.getId())
                .title(content.getTitle())
                .summary(content.getSummary())
                .body(content.getBody())
                .category(content.getCategory())
                .departmentId(content.getDepartment() != null ? content.getDepartment().getId() : null)
                .departmentName(content.getDepartment() != null ? content.getDepartment().getName() : null)
                .authorId(content.getAuthor().getId())
                .authorName("Dr. " + content.getAuthor().getFullName())
                .tags(content.getTags())
                .imageUrl(content.getImageUrl())
                .isPublished(content.getIsPublished())
                .viewCount(content.getViewCount())
                .createdAt(content.getCreatedAt())
                .build();
    }
}
