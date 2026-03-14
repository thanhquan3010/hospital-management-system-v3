package com.hospital.dto;

import com.hospital.enums.ContentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HealthContentRequest {
    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Summary is required")
    private String summary;

    @NotBlank(message = "Body is required")
    private String body;

    @NotNull(message = "Category is required")
    private ContentCategory category;

    private Long departmentId;

    private String tags;
    private String imageUrl;
}
