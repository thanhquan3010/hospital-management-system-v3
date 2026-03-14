package com.hospital.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.SymptomCheckDTO;
import com.hospital.dto.SymptomCheckRequest;
import com.hospital.entity.Department;
import com.hospital.entity.SymptomCheck;
import com.hospital.entity.User;
import com.hospital.enums.UrgencyLevel;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.SymptomCheckRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Honest Name: Rule-Based Symptom Router
 * Note: This module uses basic keyword matching, it is not an AI.
 */
@Service
@RequiredArgsConstructor
public class SymptomCheckerService {

    private final SymptomCheckRepository checkRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public SymptomCheckDTO analyzeSymptoms(SymptomCheckRequest request, Long userId) {
        User user = null;
        if (userId != null) {
            user = userRepository.findById(userId).orElse(null);
        }

        // Extremely simplified "AI" rules
        UrgencyLevel urgency = UrgencyLevel.LOW;
        String recommendedDeptName = "General Practice";
        String notes = "Please consult a general practitioner for further evaluation.";

        String symptomsText = String.join(" ", request.getSymptoms()).toLowerCase();

        if (symptomsText.contains("chest pain") || symptomsText.contains("breathing")
                || symptomsText.contains("heart")) {
            urgency = UrgencyLevel.EMERGENCY;
            recommendedDeptName = "Cardiology";
            notes = "Seek immediate emergency medical attention.";
        } else if (symptomsText.contains("bone") || symptomsText.contains("fracture")
                || symptomsText.contains("severe pain")) {
            urgency = UrgencyLevel.HIGH;
            recommendedDeptName = "Orthopedics";
            notes = "Please visit the ER or an orthopedist as soon as possible.";
        } else if (symptomsText.contains("fever") && symptomsText.contains("cough")) {
            urgency = UrgencyLevel.MODERATE;
            recommendedDeptName = "Internal Medicine";
        } else if (symptomsText.contains("headache") || symptomsText.contains("dizzy")) {
            urgency = UrgencyLevel.MODERATE;
            recommendedDeptName = "Neurology";
        } else if (symptomsText.contains("skin") || symptomsText.contains("rash")) {
            urgency = UrgencyLevel.LOW;
            recommendedDeptName = "Dermatology";
        } else if (symptomsText.contains("eye") || symptomsText.contains("vision")) {
            urgency = UrgencyLevel.MODERATE;
            recommendedDeptName = "Ophthalmology";
        } else if (request.getAge() < 12) {
            recommendedDeptName = "Pediatrics";
        }

        // Find department by name or use a default
        String finalDeptName = recommendedDeptName;
        Department recommendedDept = departmentRepository.findAll().stream()
                .filter(d -> d.getName().equalsIgnoreCase(finalDeptName))
                .findFirst()
                .orElse(null);

        String symptomsJson;
        try {
            symptomsJson = objectMapper.writeValueAsString(request.getSymptoms());
        } catch (JsonProcessingException e) {
            symptomsJson = "[]";
        }

        SymptomCheck check = SymptomCheck.builder()
                .user(user)
                .symptoms(symptomsJson)
                .bodyArea(request.getBodyArea())
                .age(request.getAge())
                .gender(request.getGender())
                .urgencyResult(urgency)
                .recommendedDepartment(recommendedDept)
                .notes(notes)
                .build();

        return toDTO(checkRepository.save(check));
    }

    public List<SymptomCheckDTO> getHistory(Long userId) {
        return checkRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    public SymptomCheckDTO getById(Long id) {
        return toDTO(checkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Symptom check record not found")));
    }

    private SymptomCheckDTO toDTO(SymptomCheck check) {
        List<String> symptomList;
        try {
            symptomList = objectMapper.readValue(check.getSymptoms(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException e) {
            symptomList = List.of();
        }

        return SymptomCheckDTO.builder()
                .id(check.getId())
                .userId(check.getUser() != null ? check.getUser().getId() : null)
                .symptoms(symptomList)
                .bodyArea(check.getBodyArea())
                .age(check.getAge())
                .gender(check.getGender())
                .urgencyResult(check.getUrgencyResult())
                .recommendedDepartmentId(
                        check.getRecommendedDepartment() != null ? check.getRecommendedDepartment().getId() : null)
                .departmentName(
                        check.getRecommendedDepartment() != null ? check.getRecommendedDepartment().getName() : null)
                .notes(check.getNotes())
                .createdAt(check.getCreatedAt())
                .build();
    }
}
