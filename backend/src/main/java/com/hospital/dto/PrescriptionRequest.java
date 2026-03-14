package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionRequest {
    @NotNull
    private Long appointmentId;

    @NotBlank
    private String diagnosis;

    private String notes;

    @NotEmpty
    private List<PrescriptionItemRequest> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PrescriptionItemRequest {
        @NotNull
        private Long medicationId;

        @NotBlank
        private String dosage;

        @NotBlank
        private String frequency;

        @NotNull
        private Integer durationDays;

        private String instructions;
    }
}
