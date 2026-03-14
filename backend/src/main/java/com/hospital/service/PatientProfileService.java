package com.hospital.service;

import com.hospital.dto.PatientProfileDTO;
import com.hospital.dto.PatientProfileRequest;
import com.hospital.entity.PatientProfile;
import com.hospital.entity.User;
import com.hospital.enums.RelationshipType;
import com.hospital.repository.PatientProfileRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientProfileService {
    private final PatientProfileRepository patientProfileRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<PatientProfileDTO> getMyProfiles(Long userId) {
        return patientProfileRepository.findByUserId(userId).stream()
                .map(this::mapToDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PatientProfileDTO getProfileById(Long id) {
        PatientProfile profile = patientProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        return mapToDTO(profile);
    }

    @Transactional
    public PatientProfileDTO createSelfProfile(Long userId, PatientProfileRequest request) {
        // verify no self profile exists
        boolean hasSelf = patientProfileRepository.findByUserId(userId).stream().anyMatch(PatientProfile::getIsSelf);
        if (hasSelf) {
            throw new RuntimeException("Self profile already exists");
        }
        User user = userRepository.findById(userId).orElseThrow();
        PatientProfile profile = createProfileFromRequest(user, request);
        profile.setIsSelf(true);
        profile.setRelationshipType(RelationshipType.SELF);
        return mapToDTO(patientProfileRepository.save(profile));
    }

    @Transactional
    public PatientProfileDTO createDependentProfile(Long userId, PatientProfileRequest request) {
        User user = userRepository.findById(userId).orElseThrow();
        PatientProfile profile = createProfileFromRequest(user, request);
        profile.setIsSelf(false);
        profile.setRelationshipType(request.getRelationshipType() != null ? request.getRelationshipType() : RelationshipType.OTHER);
        return mapToDTO(patientProfileRepository.save(profile));
    }

    @Transactional
    public PatientProfileDTO updateProfile(Long id, PatientProfileRequest request, Long userId) {
        PatientProfile profile = patientProfileRepository.findById(id).orElseThrow();
        // verify ownership
        if (!profile.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized profile access");
        }
        profile.setFullName(request.getFullName());
        profile.setDob(request.getDob());
        profile.setGender(request.getGender());
        profile.setPhone(request.getPhone());
        profile.setCccd(request.getCccd());
        profile.setAddress(request.getAddress());
        if (Boolean.TRUE.equals(profile.getIsSelf())) {
            profile.setRelationshipType(RelationshipType.SELF);
        } else if (request.getRelationshipType() != null) {
            profile.setRelationshipType(request.getRelationshipType());
        }
        if (request.getAvatarUrl() != null)
            profile.setAvatarUrl(request.getAvatarUrl());

        return mapToDTO(patientProfileRepository.save(profile));
    }

    @Transactional
    public void deleteProfile(Long id) {
        PatientProfile profile = patientProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        if (Boolean.TRUE.equals(profile.getIsSelf())) {
            throw new RuntimeException("Self profile cannot be deleted");
        }
        patientProfileRepository.delete(profile);
    }

    private PatientProfile createProfileFromRequest(User user, PatientProfileRequest request) {
        return PatientProfile.builder()
                .user(user)
                .fullName(request.getFullName())
                .dob(request.getDob())
                .gender(request.getGender())
                .phone(request.getPhone())
                .cccd(request.getCccd())
                .address(request.getAddress())
                .relationshipType(request.getRelationshipType())
                .isSelf(request.getIsSelf())
                .avatarUrl(request.getAvatarUrl())
                .build();
    }

    private PatientProfileDTO mapToDTO(PatientProfile profile) {
        return PatientProfileDTO.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .fullName(profile.getFullName())
                .dob(profile.getDob())
                .gender(profile.getGender())
                .phone(profile.getPhone())
                .cccd(profile.getCccd())
                .address(profile.getAddress())
                .relationshipType(profile.getRelationshipType())
                .isSelf(profile.getIsSelf())
                .avatarUrl(profile.getAvatarUrl())
                .build();
    }
}
