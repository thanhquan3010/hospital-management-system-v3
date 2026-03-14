package com.hospital.service;

import com.hospital.dto.MedicationDTO;
import com.hospital.dto.MedicationRequest;
import com.hospital.entity.Medication;
import com.hospital.repository.MedicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicationService {
    private final MedicationRepository medicationRepository;

    public List<MedicationDTO> getAllMedications() {
        return medicationRepository.findAll().stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public List<MedicationDTO> getActiveMedications() {
        return medicationRepository.findByIsActiveTrue().stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    public MedicationDTO getMedicationById(Long id) {
        return mapToDTO(medicationRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Medication not found")));
    }

    @Transactional
    public MedicationDTO createMedication(MedicationRequest request) {
        Medication medication = Medication.builder()
                .name(request.getName())
                .unit(request.getUnit())
                .description(request.getDescription())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        return mapToDTO(medicationRepository.save(medication));
    }

    @Transactional
    public MedicationDTO updateMedication(Long id, MedicationRequest request) {
        Medication medication = medicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medication not found"));
        medication.setName(request.getName());
        medication.setUnit(request.getUnit());
        medication.setDescription(request.getDescription());
        if (request.getIsActive() != null) {
            medication.setIsActive(request.getIsActive());
        }
        return mapToDTO(medicationRepository.save(medication));
    }

    @Transactional
    public void deleteMedication(Long id) {
        Medication medication = medicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medication not found"));
        medication.setIsActive(false);
        medicationRepository.save(medication);
    }

    private MedicationDTO mapToDTO(Medication medication) {
        return MedicationDTO.builder()
                .id(medication.getId())
                .name(medication.getName())
                .unit(medication.getUnit())
                .description(medication.getDescription())
                .isActive(medication.getIsActive())
                .build();
    }
}
