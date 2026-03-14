package com.hospital.service.gateway;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * VNPay payment gateway placeholder.
 * TODO: Integrate with VNPay API when credentials are available.
 *
 * VNPay Integration Steps:
 * 1. Configure VNPay merchant credentials in application.yml
 * 2. Implement HMAC-SHA512 signing for payment requests
 * 3. Build VNPay payment URL with required parameters
 * 4. Handle IPN (Instant Payment Notification) callback
 * 5. Verify response signature on return URL
 */
@Slf4j
public class VNPayGateway implements PaymentGateway {

    // TODO: Inject from @ConfigurationProperties
    // private String vnpTmnCode;
    // private String vnpHashSecret;
    // private String vnpApiUrl;
    // private String vnpReturnUrl;

    @Override
    public Map<String, Object> initiatePayment(BigDecimal amount, String description, String transactionId) {
        Map<String, Object> result = new HashMap<>();

        // TODO: Build VNPay payment URL
        // 1. Create request params: vnp_TmnCode, vnp_Amount, vnp_OrderInfo, vnp_TxnRef, etc.
        // 2. Sign with HMAC-SHA512 using vnpHashSecret
        // 3. Return redirect URL for user to complete payment on VNPay

        result.put("success", false);
        result.put("transactionRef", transactionId);
        result.put("message", "VNPay gateway not yet configured. Please use Mock gateway for testing.");

        log.warn("[VNPay] Gateway not configured — payment for amount {} rejected", amount);
        return result;
    }

    @Override
    public Map<String, Object> verifyPayment(String transactionRef) {
        Map<String, Object> result = new HashMap<>();

        // TODO: Call VNPay query API to verify payment status
        result.put("verified", false);
        result.put("status", "NOT_CONFIGURED");

        return result;
    }

    @Override
    public Map<String, Object> refundPayment(String transactionRef, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();

        // TODO: Call VNPay refund API
        result.put("success", false);
        result.put("refundRef", null);

        log.warn("[VNPay] Refund not supported yet for ref: {}", transactionRef);
        return result;
    }

    @Override
    public String getGatewayName() {
        return "VNPAY";
    }
}
