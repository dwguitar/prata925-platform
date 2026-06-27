package com.prata925.domain.port.out;

import com.prata925.domain.model.OrderRecord;
import com.prata925.domain.model.OrderStatus;
import com.prata925.domain.model.PaymentRecord;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepositoryPort {
    Optional<OrderRecord> findById(UUID orderId);

    Optional<OrderRecord> findByIdempotencyKey(String key);

    List<OrderRecord> findByCustomerId(UUID customerId);

    List<OrderRecord> findAll(Optional<OrderStatus> status);

    OrderRecord createOrder(
            UUID customerId,
            UUID cartId,
            UUID addressId,
            OrderStatus status,
            long subtotalCents,
            long shippingCents,
            long totalCents,
            String shippingCode,
            String idempotencyKey,
            List<OrderItemInput> items);

    void updateStatus(UUID orderId, OrderStatus status, String message);

    void markPaid(UUID orderId, Instant paidAt);

    PaymentRecord createPayment(PaymentRecord payment);

    Optional<PaymentRecord> findPaymentByOrderId(UUID orderId);

    void updatePaymentStatus(UUID paymentId, String status, String externalId);

    boolean webhookEventProcessed(String externalEventId);

    void saveWebhookEvent(String externalEventId, String payloadJson);

    record OrderItemInput(UUID productId, UUID variantId, String productName, int quantity, long unitPriceCents) {}
}
