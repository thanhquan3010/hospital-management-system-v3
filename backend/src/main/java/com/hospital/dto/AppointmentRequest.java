package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AppointmentRequest {
    @NotNull
    private Long patientProfileId;
    @NotNull
    private Long doctorId;
    @NotNull
    private Long departmentId;
    @NotNull
    private Long slotId;
    @NotNull
    private LocalDate appointmentDate;
    private String reason;
}
