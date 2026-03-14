package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicationRequest {
    @NotBlank
    private String name;

    @NotBlank
    private String unit;

    private String description;

    private Boolean isActive;
}
