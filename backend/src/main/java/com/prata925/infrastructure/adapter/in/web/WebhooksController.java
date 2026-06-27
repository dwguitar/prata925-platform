package com.prata925.infrastructure.adapter.in.web;

import com.prata925.application.service.PaymentWebhookService;
import com.prata925.infrastructure.adapter.in.web.api.WebhooksApi;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebhooksController implements WebhooksApi {

    private final PaymentWebhookService paymentWebhookService;

    public WebhooksController(PaymentWebhookService paymentWebhookService) {
        this.paymentWebhookService = paymentWebhookService;
    }

    @Override
    public ResponseEntity<Void> mercadoPagoWebhook(Map<String, Object> body) {
        paymentWebhookService.handleMercadoPagoWebhook(body, null);
        return ResponseEntity.ok().build();
    }
}
