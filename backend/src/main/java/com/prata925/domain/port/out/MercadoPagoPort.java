package com.prata925.domain.port.out;

import java.util.Map;
import java.util.UUID;

public interface MercadoPagoPort {
    PaymentResult createPixPayment(UUID orderId, long amountCents, String description);

    PaymentResult createCardPayment(UUID orderId, long amountCents, String cardToken);

    PaymentResult createBoletoPayment(UUID orderId, long amountCents, String description);

    PaymentStatus getPaymentStatus(String externalId);

    boolean validateWebhookSignature(Map<String, Object> payload, String signature);

    record PaymentResult(
            String externalId,
            String status,
            String pixQrCode,
            String pixCopyPaste,
            String boletoBarcode,
            String boletoTicketUrl,
            String boletoDueDate) {}

    record PaymentStatus(String status) {}
}
