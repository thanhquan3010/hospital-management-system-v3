package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Published when stock levels fall below the par level for pharmacy or general inventory,
 * triggering cross-domain alerts and procurement suggestions.
 */
@Getter
public class StockLowEvent extends ApplicationEvent {
    private final String domain;
    private final Long itemId;
    private final String itemName;
    private final Integer currentQuantity;
    private final Integer parLevel;
    private final Long facilityId;

    public StockLowEvent(Object source, String domain, Long itemId, String itemName,
            Integer currentQuantity, Integer parLevel, Long facilityId) {
        super(source);
        this.domain = domain;
        this.itemId = itemId;
        this.itemName = itemName;
        this.currentQuantity = currentQuantity;
        this.parLevel = parLevel;
        this.facilityId = facilityId;
    }
}
