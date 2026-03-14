package com.hospital.dto;

import com.hospital.enums.DoctorStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DoctorDTO {
    private Long id;
    private Long userId;
    private Long departmentId;
    private String departmentName;
    private String fullName;
    private String title;
    private String specialty;
    private DoctorStatus status;
    private String avatarUrl;
}
