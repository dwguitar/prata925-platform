package com.prata925.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prata925.domain.model.Customer;
import com.prata925.domain.model.OrderRecord;
import com.prata925.domain.model.PaymentRecord;
import com.prata925.domain.port.out.CustomerRepositoryPort;
import com.prata925.domain.port.out.MercadoPagoPort;
import com.prata925.domain.port.out.OrderRepositoryPort;
import com.prata925.domain.port.out.OutboxRepositoryPort;
import com.prata925.infrastructure.adapter.out.integration.MockMercadoPagoAdapter;
import com.prata925.infrastructure.config.RabbitConfig;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentWebhookService {

    private static final Logger log = LoggerFactory.getLogger(PaymentWebhookService.class);

    private final OrderRepositoryPort orderRepository;
    private final CustomerRepositoryPort customerRepository;
    private final MercadoPagoPort mercadoPagoPort;
    private final OutboxRepositoryPort outboxRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final MailNotificationService mailNotificationService;

    public PaymentWebhookService(
            OrderRepositoryPort orderRepository,
            CustomerRepositoryPort customerRepository,
            MercadoPagoPort mercadoPagoPort,
            OutboxRepositoryPort outboxRepository,
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper,
            MailNotificationService mailNotificationService) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.mercadoPagoPort = mercadoPagoPort;
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
        this.mailNotificationService = mailNotificationService;
    }

    @Transactional
    public void handleMercadoPagoWebhook(Map<String, Object> payload, String signature) {
        if (!mercadoPagoPort.validateWebhookSignature(payload, signature)) {
            log.warn("Invalid Mercado Pago webhook signature");
            return;
        }
        String eventId = String.valueOf(payload.getOrDefault("id", UUID.randomUUID()));
        if (orderRepository.webhookEventProcessed(eventId)) {
            return;
        }
        try {
            orderRepository.saveWebhookEvent(eventId, objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        String externalId = extractExternalPaymentId(payload);
        if (externalId == null) {
            return;
        }
        if (mercadoPagoPort instanceof MockMercadoPagoAdapter mock) {
            mock.approvePayment(externalId);
        }
        MercadoPagoPort.PaymentStatus status = mercadoPagoPort.getPaymentStatus(externalId);
        if (!"approved".equalsIgnoreCase(status.status())) {
            return;
        }
        markOrderPaidByExternalId(externalId);
    }

    @Transactional
    public void reprocessOrderWebhook(UUID orderId) {
        PaymentRecord payment = orderRepository
                .findPaymentByOrderId(orderId)
                .orElseThrow(() -> new com.prata925.domain.exception.NotFoundException("Pagamento não encontrado"));
        if (payment.externalId() != null && mercadoPagoPort instanceof MockMercadoPagoAdapter mock) {
            mock.approvePayment(payment.externalId());
        }
        markOrderPaid(orderId, payment);
    }

    private void markOrderPaidByExternalId(String externalId) {
        // Simplified: find payment by scanning - in production use indexed lookup
        orderRepository.findAll(java.util.Optional.empty()).stream()
                .map(o -> orderRepository.findPaymentByOrderId(o.id()))
                .flatMap(java.util.Optional::stream)
                .filter(p -> externalId.equals(p.externalId()))
                .findFirst()
                .ifPresent(p -> markOrderPaid(p.orderId(), p));
    }

    private void markOrderPaid(UUID orderId, PaymentRecord payment) {
        orderRepository.updatePaymentStatus(payment.id(), "approved", payment.externalId());
        orderRepository.markPaid(orderId, Instant.now());
        OrderRecord order = orderRepository.findById(orderId).orElseThrow();
        Customer customer = customerRepository.findById(order.customerId()).orElseThrow();
        Map<String, Object> event = Map.of(
                "eventType", "order.paid",
                "orderId", orderId.toString(),
                "email", customer.email());
        outboxRepository.save("order.paid", event);
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "order.paid", event);
        mailNotificationService.sendOrderPaidNotification(customer.email(), orderId.toString());
    }

    @SuppressWarnings("unchecked")
    private String extractExternalPaymentId(Map<String, Object> payload) {
        if (payload.containsKey("data") && payload.get("data") instanceof Map<?, ?> data) {
            Object id = data.get("id");
            if (id != null) {
                return String.valueOf(id);
            }
        }
        Object id = payload.get("payment_id");
        return id != null ? String.valueOf(id) : null;
    }
}
