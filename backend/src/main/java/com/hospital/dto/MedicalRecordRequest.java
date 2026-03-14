package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalRecordRequest {
    @NotNull
    private Long patientProfileId;

    private Long appointmentId;

    @NotBlank
    private String visitSummary;

    private String diagnosis;
    private String vitals;
    private String notes;
}
