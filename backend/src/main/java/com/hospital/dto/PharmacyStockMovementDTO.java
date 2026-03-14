package com.hospital.dto;

import com.hospital.enums.RxStockMovementType;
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
public class PharmacyStockMovementDTO {
    private Long id;
    private Long batchId;
    private String medicationName;
    private String medicationUnit;
    private String batchNumber;
    private String facilityName;
    private RxStockMovementType movementType;
    private Integer quantityChange;
    private Integer resultingQuantityOnHand;
    private String performedByEmail;
    private String referenceCode;
    private String notes;
    private LocalDateTime createdAt;
}
