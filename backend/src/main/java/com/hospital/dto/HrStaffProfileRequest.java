package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HrStaffProfileRequest {
    private Long userId;
    private Long departmentId;
    private Long facilityId;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Staff code is required")
    private String staffCode;

    @NotBlank(message = "Role title is required")
    private String roleTitle;

    private String phone;
    private String email;
    private String skillsSummary;
    private String trainingSummary;
}
