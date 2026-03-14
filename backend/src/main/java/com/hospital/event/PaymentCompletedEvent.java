package com.hospital.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

/**
 * Published when a payment is successfully completed,
 * triggering invoice finalization, loyalty point accrual, and insurance claim submission.
 */
@Getter
public class PaymentCompletedEvent extends ApplicationEvent {
    private final Long paymentId;
    private final Long patientUserId;
    private final Long invoiceId;
    private final BigDecimal amount;
    private final String paymentMethod;

    public PaymentCompletedEvent(Object source, Long paymentId, Long patientUserId,
            Long invoiceId, BigDecimal amount, String paymentMethod) {
        super(source);
        this.paymentId = paymentId;
        this.patientUserId = patientUserId;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }
}
