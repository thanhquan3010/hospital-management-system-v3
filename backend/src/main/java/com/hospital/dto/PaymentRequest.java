package com.hospital.dto;

import com.hospital.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequest {
    @NotNull
    private Long appointmentId;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private PaymentMethod method;
}
