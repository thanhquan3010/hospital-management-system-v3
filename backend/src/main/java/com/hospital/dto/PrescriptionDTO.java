package com.hospital.dto;

import com.hospital.enums.RxDispenseStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PrescriptionDTO {
    private Long id;
    private Long appointmentId;
    private String bookingCode;
    private Long doctorId;
    private String doctorName;
    private Long patientProfileId;
    private String patientName;
    private String diagnosis;
    private String notes;
    private Boolean emailSent;
    private RxDispenseStatus pharmacyStatus;
    private LocalDateTime createdAt;
    private List<PrescriptionItemDTO> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PrescriptionItemDTO {
        private Long id;
        private Long medicationId;
        private String medicationName;
        private String dosage;
        private String frequency;
        private Integer durationDays;
        private String instructions;
    }
}
