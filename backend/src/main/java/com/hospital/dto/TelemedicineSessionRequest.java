package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TelemedicineSessionRequest {
    @NotNull(message = "Appointment ID is required")
    private Long appointmentId;

    @NotNull(message = "Scheduled At is required")
    private LocalDateTime scheduledAt;

    private String notes;
}
