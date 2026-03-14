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
public class InsPolicyRequest {
    @NotNull(message = "Patient profile is required")
    private Long patientProfileId;

    @NotNull(message = "Payer is required")
    private Long payerId;

    @NotBlank(message = "Policy number is required")
    private String policyNumber;

    @NotBlank(message = "Member number is required")
    private String memberNumber;

    @NotBlank(message = "Plan name is required")
    private String planName;

    @NotNull(message = "Coverage start is required")
    private LocalDate coverageStart;

    @NotNull(message = "Coverage end is required")
    private LocalDate coverageEnd;

    private Boolean active;
}
