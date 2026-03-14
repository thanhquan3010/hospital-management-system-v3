package com.hospital.service;

import com.hospital.dto.FacilityDTO;
import com.hospital.dto.FacilityRequest;
import com.hospital.entity.Facility;
import com.hospital.repository.FacilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FacilityService {

    private final FacilityRepository facilityRepository;

    @Transactional(readOnly = true)
    public List<FacilityDTO> getAllFacilities() {
        return facilityRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public FacilityDTO createFacility(FacilityRequest request) {
        Facility facility = Facility.builder()
                .name(request.getName())
                .address(request.getAddress())
                .contactPhone(request.getContactPhone())
                .email(request.getEmail())
                .build();
        return mapToDTO(facilityRepository.save(facility));
    }

    @Transactional
    public FacilityDTO updateFacility(Long id, FacilityRequest request) {
        Facility facility = facilityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Facility not found"));

        facility.setName(request.getName());
        facility.setAddress(request.getAddress());
        facility.setContactPhone(request.getContactPhone());
        facility.setEmail(request.getEmail());

        return mapToDTO(facilityRepository.save(facility));
    }

    @Transactional
    public void deleteFacility(Long id) {
        facilityRepository.deleteById(id);
    }

    private FacilityDTO mapToDTO(Facility facility) {
        return FacilityDTO.builder()
                .id(facility.getId())
                .name(facility.getName())
                .address(facility.getAddress())
                .contactPhone(facility.getContactPhone())
                .email(facility.getEmail())
                .build();
    }
}
