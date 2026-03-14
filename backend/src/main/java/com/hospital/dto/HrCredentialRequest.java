package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HrCredentialRequest {
    @NotNull(message = "Staff profile is required")
    private Long staffProfileId;

    @NotBlank(message = "Credential type is required")
    private String credentialType;

    @NotBlank(message = "Credential number is required")
    private String credentialNumber;

    private String issuingAuthority;
    private LocalDate issuedAt;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    private String notes;
}
