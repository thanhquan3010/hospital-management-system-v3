package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PharmacyInventoryBatchDTO {
    private Long id;
    private Long medicationId;
    private String medicationName;
    private String medicationUnit;
    private Long facilityId;
    private String facilityName;
    private String batchNumber;
    private LocalDate expiryDate;
    private Integer quantityReceived;
    private Integer quantityOnHand;
    private Integer lowStockThreshold;
    private boolean lowStock;
    private boolean nearExpiry;
    private boolean expired;
    private String createdByEmail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
