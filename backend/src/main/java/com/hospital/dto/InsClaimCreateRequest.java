package com.hospital.dto;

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
public class InsClaimCreateRequest {
    @NotNull(message = "Invoice is required")
    private Long invoiceId;

    @NotNull(message = "Policy is required")
    private Long policyId;

    private String notes;
}
