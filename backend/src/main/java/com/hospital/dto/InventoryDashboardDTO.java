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
public class InventoryDashboardDTO {
    private long categories;
    private long items;
    private long stockLots;
    private long totalUnitsOnHand;
    private long lowStockLots;
    private long nearExpiryLots;
    private long requestedRequisitions;
    private long issuedPurchaseOrders;
    private long maintenanceDueAssets;
}
