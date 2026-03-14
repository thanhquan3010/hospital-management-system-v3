package com.hospital.service;

import com.hospital.dto.DoctorDTO;
import com.hospital.dto.DoctorRequest;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.User;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public List<DoctorDTO> getDoctors(Long departmentId) {
        List<Doctor> doctors;
        if (departmentId != null) {
            doctors = doctorRepository.findByDepartmentId(departmentId);
        } else {
            doctors = doctorRepository.findAll();
        }
        return doctors.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public DoctorDTO getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));
        return mapToDTO(doctor);
    }

    public DoctorDTO createDoctor(DoctorRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found"));

        Doctor doctor = Doctor.builder()
                .user(user)
                .department(department)
                .fullName(request.getFullName())
                .title(request.getTitle())
                .specialty(request.getSpecialty())
                .status(request.getStatus())
                .avatarUrl(request.getAvatarUrl())
                .build();
        return mapToDTO(doctorRepository.save(doctor));
    }

    public DoctorDTO updateDoctor(Long id, DoctorRequest request) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found"));
            doctor.setDepartment(department);
        }

        if (request.getFullName() != null)
            doctor.setFullName(request.getFullName());
        if (request.getTitle() != null)
            doctor.setTitle(request.getTitle());
        if (request.getSpecialty() != null)
            doctor.setSpecialty(request.getSpecialty());
        if (request.getStatus() != null)
            doctor.setStatus(request.getStatus());
        if (request.getAvatarUrl() != null)
            doctor.setAvatarUrl(request.getAvatarUrl());

        return mapToDTO(doctorRepository.save(doctor));
    }

    private DoctorDTO mapToDTO(Doctor doctor) {
        return DoctorDTO.builder()
                .id(doctor.getId())
                .userId(doctor.getUser().getId())
                .departmentId(doctor.getDepartment().getId())
                .departmentName(doctor.getDepartment().getName())
                .fullName(doctor.getFullName())
                .title(doctor.getTitle())
                .specialty(doctor.getSpecialty())
                .status(doctor.getStatus())
                .avatarUrl(doctor.getAvatarUrl())
                .build();
    }
}
