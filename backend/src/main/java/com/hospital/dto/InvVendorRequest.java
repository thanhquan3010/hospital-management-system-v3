package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvVendorRequest {
    @NotBlank(message = "Vendor name is required")
    private String name;

    private String contactName;
    private String contactPhone;
    private String contactEmail;
}
