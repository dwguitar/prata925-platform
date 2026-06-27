package com.prata925.domain.port.out;

import java.util.Map;
import java.util.UUID;

public interface MercadoPagoPort {
    PaymentResult createPixPayment(UUID orderId, long amountCents, String description);

    PaymentResult createCardPayment(UUID orderId, long amountCents, String cardToken);

    PaymentStatus getPaymentStatus(String externalId);

    boolean validateWebhookSignature(Map<String, Object> payload, String signature);

    record PaymentResult(String externalId, String status, String pixQrCode, String pixCopyPaste) {}

    record PaymentStatus(String status) {}
}
