package com.prata925.infrastructure.adapter.out.integration;

import com.prata925.domain.port.out.MercadoPagoPort;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.mercadopago", name = "mock-enabled", havingValue = "true", matchIfMissing = true)
public class MockMercadoPagoAdapter implements MercadoPagoPort {

    private final Map<String, String> paymentStatuses = new ConcurrentHashMap<>();

    @Override
    public PaymentResult createPixPayment(UUID orderId, long amountCents, String description) {
        String externalId = "mock-pix-" + orderId;
        paymentStatuses.put(externalId, "pending");
        return new PaymentResult(
                externalId,
                "pending",
                "00020126580014BR.GOV.BCB.PIX0136" + orderId,
                "00020126580014BR.GOV.BCB.PIX0136" + orderId,
                null,
                null,
                null);
    }

    @Override
    public PaymentResult createCardPayment(UUID orderId, long amountCents, String cardToken) {
        String externalId = "mock-card-" + orderId;
        paymentStatuses.put(externalId, "approved");
        return new PaymentResult(externalId, "approved", null, null, null, null, null);
    }

    @Override
    public PaymentResult createBoletoPayment(UUID orderId, long amountCents, String description) {
        String externalId = "mock-boleto-" + orderId;
        paymentStatuses.put(externalId, "pending");
        return new PaymentResult(
                externalId,
                "pending",
                null,
                null,
                "23793.38128 60000.000003 00000.000400 1 84340000006500",
                "https://www.mercadopago.com.br/payments/mock-boleto-" + orderId + "/ticket",
                java.time.LocalDate.now().plusDays(3).toString());
    }

    @Override
    public PaymentStatus getPaymentStatus(String externalId) {
        return new PaymentStatus(paymentStatuses.getOrDefault(externalId, "pending"));
    }

    @Override
    public boolean validateWebhookSignature(Map<String, Object> payload, String signature) {
        return true;
    }

    public void approvePayment(String externalId) {
        paymentStatuses.put(externalId, "approved");
    }
}
