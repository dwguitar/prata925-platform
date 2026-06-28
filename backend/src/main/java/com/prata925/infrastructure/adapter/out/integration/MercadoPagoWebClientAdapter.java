package com.prata925.infrastructure.adapter.out.integration;

import com.prata925.domain.port.out.MercadoPagoPort;
import com.prata925.infrastructure.config.AppProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@ConditionalOnProperty(prefix = "app.mercadopago", name = "mock-enabled", havingValue = "false")
public class MercadoPagoWebClientAdapter implements MercadoPagoPort {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoWebClientAdapter.class);

    private final WebClient webClient;
    private final AppProperties appProperties;

    public MercadoPagoWebClientAdapter(WebClient.Builder webClientBuilder, AppProperties appProperties) {
        this.appProperties = appProperties;
        this.webClient = webClientBuilder
                .baseUrl("https://api.mercadopago.com")
                .defaultHeader("Authorization", "Bearer " + appProperties.mercadopago().accessToken())
                .build();
    }

    @Override
    @Retry(name = "mercadopago")
    @CircuitBreaker(name = "mercadopago", fallbackMethod = "fallbackPix")
    public PaymentResult createPixPayment(UUID orderId, long amountCents, String description) {
        Map<?, ?> response = webClient
                .post()
                .uri("/v1/payments")
                .bodyValue(Map.of(
                        "transaction_amount", amountCents / 100.0,
                        "description", description,
                        "payment_method_id", "pix",
                        "external_reference", orderId.toString()))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        if (response == null) {
            throw new IllegalStateException("Empty Mercado Pago response");
        }
        return new PaymentResult(
                String.valueOf(response.get("id")),
                String.valueOf(response.get("status")),
                extractNested(response, "point_of_interaction", "transaction_data", "qr_code_base64"),
                extractNested(response, "point_of_interaction", "transaction_data", "qr_code"),
                null,
                null,
                null);
    }

    @Override
    @Retry(name = "mercadopago")
    @CircuitBreaker(name = "mercadopago")
    public PaymentResult createCardPayment(UUID orderId, long amountCents, String cardToken) {
        Map<?, ?> response = webClient
                .post()
                .uri("/v1/payments")
                .bodyValue(Map.of(
                        "transaction_amount", amountCents / 100.0,
                        "token", cardToken,
                        "external_reference", orderId.toString()))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        return new PaymentResult(
                String.valueOf(response.get("id")),
                String.valueOf(response.get("status")),
                null,
                null,
                null,
                null,
                null);
    }

    @Override
    @Retry(name = "mercadopago")
    @CircuitBreaker(name = "mercadopago")
    public PaymentResult createBoletoPayment(UUID orderId, long amountCents, String description) {
        Map<?, ?> response = webClient
                .post()
                .uri("/v1/payments")
                .bodyValue(Map.of(
                        "transaction_amount", amountCents / 100.0,
                        "description", description,
                        "payment_method_id", "bolbradesco",
                        "external_reference", orderId.toString()))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        if (response == null) {
            throw new IllegalStateException("Empty Mercado Pago response");
        }
        String dueDate = response.get("date_of_expiration") != null
                ? String.valueOf(response.get("date_of_expiration")).substring(0, 10)
                : null;
        return new PaymentResult(
                String.valueOf(response.get("id")),
                String.valueOf(response.get("status")),
                null,
                null,
                extractNested(response, "transaction_details", "barcode", "content"),
                extractNested(response, "transaction_details", "external_resource_url"),
                dueDate);
    }

    @Override
    public PaymentStatus getPaymentStatus(String externalId) {
        Map<?, ?> response = webClient
                .get()
                .uri("/v1/payments/{id}", externalId)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        return new PaymentStatus(String.valueOf(response.get("status")));
    }

    @Override
    public boolean validateWebhookSignature(Map<String, Object> payload, String signature) {
        String secret = appProperties.mercadopago().webhookSecret();
        return secret == null || secret.isBlank() || secret.equals(signature);
    }

    @SuppressWarnings("unused")
    private PaymentResult fallbackPix(UUID orderId, long amountCents, String description, Throwable t) {
        log.warn("Mercado Pago PIX fallback for order {}: {}", orderId, t.getMessage());
        return new PaymentResult("fallback-" + orderId, "pending", null, null, null, null, null);
    }

    @SuppressWarnings("unchecked")
    private String extractNested(Map<?, ?> map, String... keys) {
        Object current = map;
        for (String key : keys) {
            if (!(current instanceof Map<?, ?> nested)) {
                return null;
            }
            current = nested.get(key);
        }
        return current != null ? String.valueOf(current) : null;
    }
}
