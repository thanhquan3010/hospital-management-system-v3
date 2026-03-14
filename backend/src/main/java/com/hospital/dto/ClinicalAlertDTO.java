package com.hospital.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClinicalAlertDTO {
    private String alertType;
    private String severity;
    private String message;
    private String drug1;
    private String drug2;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InteractionCheckResult {
        private boolean hasInteractions;
        private boolean hasAllergyConflicts;
        private List<ClinicalAlertDTO> alerts;
    }
}
