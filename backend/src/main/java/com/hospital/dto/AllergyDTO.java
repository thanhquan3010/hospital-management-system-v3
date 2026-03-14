package com.hospital.dto;

import com.hospital.enums.AllergySeverity;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AllergyDTO {
    private Long id;
    private Long patientProfileId;
    private String allergen;
    private AllergySeverity severity;
    private String notes;
    private LocalDateTime createdAt;
}
