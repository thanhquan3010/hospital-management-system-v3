package com.hospital.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicationDTO {
    private Long id;
    private String name;
    private String unit;
    private String description;
    private Boolean isActive;
}
