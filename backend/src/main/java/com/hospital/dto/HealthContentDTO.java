package com.hospital.dto;

import com.hospital.enums.ContentCategory;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class HealthContentDTO {
    private Long id;
    private String title;
    private String summary;
    private String body;
    private ContentCategory category;

    private Long departmentId;
    private String departmentName;

    private Long authorId;
    private String authorName;

    private String tags;
    private String imageUrl;
    private Boolean isPublished;
    private Integer viewCount;
    private LocalDateTime createdAt;
}
