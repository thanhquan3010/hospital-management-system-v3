package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityRequest {
    @NotBlank(message = "Facility name is required")
    private String name;

    @NotBlank(message = "Address is required")
    private String address;

    private String contactPhone;
    private String email;
}
