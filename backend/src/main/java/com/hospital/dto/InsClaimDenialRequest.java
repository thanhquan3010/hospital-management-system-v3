package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsClaimDenialRequest {
    @NotBlank(message = "Denial reason code is required")
    private String reasonCode;

    @NotBlank(message = "Denial summary is required")
    private String reasonSummary;

    @NotNull(message = "Denial due date is required")
    private LocalDateTime dueAt;

    private String notes;
}
