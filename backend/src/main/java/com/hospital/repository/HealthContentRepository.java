package com.hospital.repository;

import com.hospital.entity.HealthContent;
import com.hospital.enums.ContentCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealthContentRepository extends JpaRepository<HealthContent, Long> {
    List<HealthContent> findByIsPublishedTrueOrderByCreatedAtDesc();

    List<HealthContent> findByCategoryAndIsPublishedTrueOrderByCreatedAtDesc(ContentCategory category);

    List<HealthContent> findByDepartmentIdAndIsPublishedTrueOrderByCreatedAtDesc(Long departmentId);

    @Query("SELECT h FROM HealthContent h WHERE h.isPublished = true AND " +
            "(LOWER(h.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(h.tags) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<HealthContent> searchByTitleOrTags(@Param("query") String query);
}
