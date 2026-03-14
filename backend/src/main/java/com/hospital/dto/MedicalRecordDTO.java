package com.hospital.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalRecordDTO {
    private Long id;
    private Long patientProfileId;
    private String patientName;
    private Long appointmentId;
    private Long doctorId;
    private String doctorName;
    private String departmentName;
    private String visitSummary;
    private String diagnosis;
    private String vitals;
    private String notes;
    private LocalDateTime createdAt;
}
