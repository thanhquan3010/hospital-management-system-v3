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
public class InsPriorAuthorizationRequest {
    @NotNull(message = "Patient profile is required")
    private Long patientProfileId;

    private Long policyId;

    private Long appointmentId;

    private Long prescriptionId;

    private Long invoiceId;

    @NotBlank(message = "Requested service is required")
    private String requestedService;

    @NotBlank(message = "Service type is required")
    private String serviceType;

    @NotBlank(message = "Justification is required")
    private String justification;

    private String notes;
}
