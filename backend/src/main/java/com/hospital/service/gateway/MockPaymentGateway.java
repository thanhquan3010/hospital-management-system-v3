package com.hospital.service.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Mock payment gateway for development and testing.
 * Simulates payment processing with a configurable success rate.
 */
@Component
@Slf4j
public class MockPaymentGateway implements PaymentGateway {

    // 90% success rate by default
    private double successRate = 0.9;

    @Override
    public Map<String, Object> initiatePayment(BigDecimal amount, String description, String transactionId) {
        Map<String, Object> result = new HashMap<>();
        boolean success = Math.random() < successRate;

        String transactionRef = "MOCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        result.put("success", success);
        result.put("transactionRef", transactionRef);
        result.put("message", success ? "Payment processed successfully" : "Payment declined — insufficient funds (mock)");

        log.info("[MockGateway] Payment {} — amount: {}, ref: {}, desc: {}",
                success ? "SUCCESS" : "FAILED", amount, transactionRef, description);

        return result;
    }

    @Override
    public Map<String, Object> verifyPayment(String transactionRef) {
        Map<String, Object> result = new HashMap<>();
        result.put("verified", true);
        result.put("status", "COMPLETED");

        log.info("[MockGateway] Payment verified: {}", transactionRef);
        return result;
    }

    @Override
    public Map<String, Object> refundPayment(String transactionRef, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        String refundRef = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        result.put("success", true);
        result.put("refundRef", refundRef);

        log.info("[MockGateway] Refund processed: {} -> refundRef: {}, amount: {}", transactionRef, refundRef, amount);
        return result;
    }

    @Override
    public String getGatewayName() {
        return "MOCK";
    }

    public void setSuccessRate(double successRate) {
        this.successRate = successRate;
    }
}
