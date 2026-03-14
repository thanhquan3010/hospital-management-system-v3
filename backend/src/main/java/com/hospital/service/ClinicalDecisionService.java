package com.hospital.service;

import com.hospital.dto.ClinicalAlertDTO;
import com.hospital.entity.Allergy;
import com.hospital.entity.DrugInteraction;
import com.hospital.repository.AllergyRepository;
import com.hospital.repository.DrugInteractionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClinicalDecisionService {

    private final DrugInteractionRepository drugInteractionRepository;
    private final AllergyRepository allergyRepository;

    public ClinicalAlertDTO.InteractionCheckResult checkInteractions(Long patientProfileId, List<String> drugNames) {
        List<ClinicalAlertDTO> alerts = new ArrayList<>();
        boolean hasInteractions = false;
        boolean hasAllergyConflicts = false;

        // Check drug-drug interactions
        for (int i = 0; i < drugNames.size(); i++) {
            for (int j = i + 1; j < drugNames.size(); j++) {
                List<DrugInteraction> interactions = drugInteractionRepository
                        .findInteractionBetween(drugNames.get(i), drugNames.get(j));

                for (DrugInteraction interaction : interactions) {
                    hasInteractions = true;
                    alerts.add(ClinicalAlertDTO.builder()
                            .alertType("DRUG_INTERACTION")
                            .severity(interaction.getSeverity())
                            .message(interaction.getDescription())
                            .drug1(interaction.getDrug1Name())
                            .drug2(interaction.getDrug2Name())
                            .build());
                }
            }
        }

        // Check against patient allergies
        if (patientProfileId != null) {
            List<Allergy> patientAllergies = allergyRepository.findByPatientProfileId(patientProfileId);

            for (String drugName : drugNames) {
                for (Allergy allergy : patientAllergies) {
                    if (drugName.toLowerCase().contains(allergy.getAllergen().toLowerCase()) ||
                            allergy.getAllergen().toLowerCase().contains(drugName.toLowerCase())) {
                        hasAllergyConflicts = true;
                        alerts.add(ClinicalAlertDTO.builder()
                                .alertType("ALLERGY_CONFLICT")
                                .severity(allergy.getSeverity().name())
                                .message("Patient is allergic to " + allergy.getAllergen() +
                                        " (Severity: " + allergy.getSeverity() + ")")
                                .drug1(drugName)
                                .drug2(allergy.getAllergen())
                                .build());
                    }
                }
            }
        }

        return ClinicalAlertDTO.InteractionCheckResult.builder()
                .hasInteractions(hasInteractions)
                .hasAllergyConflicts(hasAllergyConflicts)
                .alerts(alerts)
                .build();
    }
}
