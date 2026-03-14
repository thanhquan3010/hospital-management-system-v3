package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HrLeaveRequestCreateRequest {
    @NotNull(message = "Staff profile is required")
    private Long staffProfileId;

    @NotBlank(message = "Leave type is required")
    private String leaveType;

    @NotNull(message = "Leave start date is required")
    private LocalDate startDate;

    @NotNull(message = "Leave end date is required")
    private LocalDate endDate;

    @NotBlank(message = "Leave reason is required")
    private String reason;
}
