package com.hospital.dto;

import com.hospital.enums.LabCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LabResultRequest {
    @NotNull
    private Long patientProfileId;

    private Long appointmentId;

    @NotBlank
    private String testName;

    @NotNull
    private LabCategory testCategory;

    @NotBlank
    private String result;

    private String unit;
    private String referenceRange;
    private Boolean isAbnormal;
    private String notes;
}
