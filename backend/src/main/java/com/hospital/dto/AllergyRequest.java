package com.hospital.dto;

import com.hospital.enums.AllergySeverity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllergyRequest {
    @NotNull
    private Long patientProfileId;

    @NotBlank
    private String allergen;

    @NotNull
    private AllergySeverity severity;

    private String notes;
}
