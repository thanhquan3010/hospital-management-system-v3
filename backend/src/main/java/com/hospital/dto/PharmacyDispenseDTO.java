package com.hospital.dto;

import com.hospital.enums.RxDispenseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PharmacyDispenseDTO {
    private Long id;
    private Long prescriptionId;
    private Long appointmentId;
    private String bookingCode;
    private String patientName;
    private String doctorName;
    private String diagnosis;
    private RxDispenseStatus status;
    private String fulfillmentNotes;
    private String processedByEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime verifiedAt;
    private LocalDateTime readyAt;
    private LocalDateTime dispensedAt;
    private LocalDateTime cancelledAt;
    private List<PharmacyDispenseItemDTO> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PharmacyDispenseItemDTO {
        private Long id;
        private Long prescriptionItemId;
        private String medicationName;
        private String dosage;
        private String frequency;
        private Integer durationDays;
        private String instructions;
        private Integer quantityRequired;
        private Integer quantityAllocated;
        private List<PharmacyDispenseAllocationDTO> allocatedBatches;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PharmacyDispenseAllocationDTO {
        private Long id;
        private Long inventoryBatchId;
        private String batchNumber;
        private String facilityName;
        private LocalDate expiryDate;
        private Integer quantityAllocated;
    }
}
