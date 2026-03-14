package com.hospital.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvoiceRequest {
    @NotNull
    private Long patientProfileId;

    private Long appointmentId;

    private BigDecimal tax;
    private BigDecimal discount;
    private String notes;

    @NotNull
    private List<InvoiceItemRequest> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InvoiceItemRequest {
        private String description;
        private Integer quantity;
        private BigDecimal unitPrice;
    }
}
