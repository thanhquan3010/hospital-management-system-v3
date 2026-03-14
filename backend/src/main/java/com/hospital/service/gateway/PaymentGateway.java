package com.hospital.service.gateway;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Strategy pattern interface for payment gateway integrations.
 */
public interface PaymentGateway {

    /**
     * Initiate a payment transaction.
     *
     * @param amount        the payment amount
     * @param description   description of the payment
     * @param transactionId internal transaction reference
     * @return a result map containing: "success" (Boolean), "transactionRef" (String), "message" (String)
     */
    Map<String, Object> initiatePayment(BigDecimal amount, String description, String transactionId);

    /**
     * Verify the status of a payment.
     *
     * @param transactionRef the transaction reference from initiatePayment
     * @return a result map containing: "verified" (Boolean), "status" (String)
     */
    Map<String, Object> verifyPayment(String transactionRef);

    /**
     * Process a refund for a completed payment.
     *
     * @param transactionRef the original transaction reference
     * @param amount         the amount to refund
     * @return a result map containing: "success" (Boolean), "refundRef" (String)
     */
    Map<String, Object> refundPayment(String transactionRef, BigDecimal amount);

    /**
     * Get the gateway name identifier.
     */
    String getGatewayName();
}
