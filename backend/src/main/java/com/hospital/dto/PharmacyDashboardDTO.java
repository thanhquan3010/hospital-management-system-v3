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
public class PharmacyDashboardDTO {
    private long totalDispenses;
    private long pendingVerification;
    private long verified;
    private long readyForPickup;
    private long dispensed;
    private long cancelled;
    private long totalInventoryBatches;
    private long totalUnitsOnHand;
    private long lowStockBatches;
    private long nearExpiryBatches;
    private long expiredBatches;
}
