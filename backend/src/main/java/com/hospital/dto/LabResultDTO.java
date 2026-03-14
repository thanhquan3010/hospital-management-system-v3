package com.hospital.dto;

import com.hospital.enums.LabCategory;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabResultDTO {
    private Long id;
    private Long patientProfileId;
    private String patientName;
    private Long appointmentId;
    private String testName;
    private LabCategory testCategory;
    private String result;
    private String unit;
    private String referenceRange;
    private Boolean isAbnormal;
    private String notes;
    private String uploadedByName;
    private LocalDateTime createdAt;
}
