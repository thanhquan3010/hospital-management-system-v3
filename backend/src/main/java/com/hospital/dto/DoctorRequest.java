package com.hospital.dto;

import com.hospital.enums.DoctorStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DoctorRequest {
    @NotNull
    private Long userId;
    @NotNull
    private Long departmentId;
    @NotBlank
    private String fullName;
    private String title;
    private String specialty;
    private DoctorStatus status;
    private String avatarUrl;
}
