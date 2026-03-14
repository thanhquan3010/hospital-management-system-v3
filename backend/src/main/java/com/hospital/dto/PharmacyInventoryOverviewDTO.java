package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PharmacyInventoryOverviewDTO {
    private long totalBatches;
    private long totalUnitsOnHand;
    private long lowStockBatches;
    private long nearExpiryBatches;
    private long expiredBatches;
}
