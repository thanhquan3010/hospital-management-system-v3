package com.hospital.dto;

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
public class HrShiftAssignmentRequest {
    @NotNull(message = "Staff profile is required")
    private Long staffProfileId;

    @NotNull(message = "Shift template is required")
    private Long shiftTemplateId;

    @NotNull(message = "Shift date is required")
    private LocalDate shiftDate;

    private String notes;
}
