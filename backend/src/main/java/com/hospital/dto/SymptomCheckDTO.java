package com.hospital.dto;

import com.hospital.enums.UrgencyLevel;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class SymptomCheckDTO {
    private Long id;
    private Long userId;
    private List<String> symptoms;
    private String bodyArea;
    private Integer age;
    private String gender;

    private UrgencyLevel urgencyResult;
    private Long recommendedDepartmentId;
    private String departmentName;
    private String notes;

    private LocalDateTime createdAt;
}
