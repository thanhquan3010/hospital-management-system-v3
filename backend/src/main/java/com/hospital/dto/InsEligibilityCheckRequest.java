package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class InsEligibilityCheckRequest {
    @NotNull(message = "Policy is required")
    private Long policyId;

    private Long appointmentId;

    private Long invoiceId;

    @NotBlank(message = "Eligibility response summary is required")
    private String responseSummary;
}
