package com.hospital.dto;

import com.hospital.enums.SessionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TelemedicineSessionDTO {
    private Long id;
    private Long appointmentId;
    private Long doctorId;
    private Long patientProfileId;

    private String doctorName;
    private String patientName;
    private String departmentName;

    private String sessionUrl;
    private SessionStatus status;
    private LocalDateTime scheduledAt;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private String notes;
    private Boolean consentGiven;
    private LocalDateTime createdAt;
}
