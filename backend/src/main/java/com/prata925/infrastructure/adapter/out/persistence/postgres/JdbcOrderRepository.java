package com.prata925.infrastructure.adapter.out.persistence.postgres;

import com.prata925.domain.model.OrderItemRecord;
import com.prata925.domain.model.OrderRecord;
import com.prata925.domain.model.OrderStatus;
import com.prata925.domain.model.OrderTimelineRecord;
import com.prata925.domain.model.PaymentRecord;
import com.prata925.domain.port.out.OrderRepositoryPort;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcOrderRepository implements OrderRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcOrderRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<OrderRecord> findById(UUID orderId) {
        return findOrders("o.id = :id", new MapSqlParameterSource("id", orderId)).stream().findFirst();
    }

    @Override
    public Optional<OrderRecord> findByIdempotencyKey(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        return findOrders("o.idempotency_key = :key", new MapSqlParameterSource("key", key)).stream().findFirst();
    }

    @Override
    public List<OrderRecord> findByCustomerId(UUID customerId) {
        return findOrders("o.customer_id = :customerId", new MapSqlParameterSource("customerId", customerId));
    }

    @Override
    public List<OrderRecord> findAll(Optional<OrderStatus> status) {
        if (status.isPresent()) {
            return findOrders(
                    "o.status = :status",
                    new MapSqlParameterSource("status", status.get().name()));
        }
        return findOrders("1=1", new MapSqlParameterSource());
    }

    @Override
    public OrderRecord createOrder(
            UUID customerId,
            UUID cartId,
            UUID addressId,
            OrderStatus status,
            long subtotalCents,
            long shippingCents,
            long totalCents,
            String shippingCode,
            String idempotencyKey,
            List<OrderItemInput> items) {
        UUID orderId = UUID.randomUUID();
        jdbc.update(
                """
                INSERT INTO orders (id, customer_id, cart_id, address_id, status, subtotal_cents, shipping_cents,
                    total_cents, shipping_code, idempotency_key)
                VALUES (:id, :customerId, :cartId, :addressId, :status, :subtotal, :shipping, :total, :shippingCode, :idempotencyKey)
                """,
                new MapSqlParameterSource()
                        .addValue("id", orderId)
                        .addValue("customerId", customerId)
                        .addValue("cartId", cartId)
                        .addValue("addressId", addressId)
                        .addValue("status", status.name())
                        .addValue("subtotal", subtotalCents)
                        .addValue("shipping", shippingCents)
                        .addValue("total", totalCents)
                        .addValue("shippingCode", shippingCode)
                        .addValue("idempotencyKey", idempotencyKey));
        for (OrderItemInput item : items) {
            jdbc.update(
                    """
                    INSERT INTO order_items (id, order_id, product_id, variant_id, product_name, quantity, unit_price_cents)
                    VALUES (:id, :orderId, :productId, :variantId, :productName, :quantity, :unitPrice)
                    """,
                    new MapSqlParameterSource()
                            .addValue("id", UUID.randomUUID())
                            .addValue("orderId", orderId)
                            .addValue("productId", item.productId())
                            .addValue("variantId", item.variantId())
                            .addValue("productName", item.productName())
                            .addValue("quantity", item.quantity())
                            .addValue("unitPrice", item.unitPriceCents()));
        }
        addTimeline(orderId, status.name(), "Pedido criado");
        return findById(orderId).orElseThrow();
    }

    @Override
    public void updateStatus(UUID orderId, OrderStatus status, String message) {
        jdbc.update(
                "UPDATE orders SET status = :status WHERE id = :id",
                new MapSqlParameterSource().addValue("status", status.name()).addValue("id", orderId));
        addTimeline(orderId, status.name(), message);
    }

    @Override
    public void markPaid(UUID orderId, Instant paidAt) {
        jdbc.update(
                "UPDATE orders SET status = 'PAID', paid_at = :paidAt WHERE id = :id",
                new MapSqlParameterSource().addValue("paidAt", Timestamp.from(paidAt)).addValue("id", orderId));
        addTimeline(orderId, OrderStatus.PAID.name(), "Pagamento confirmado");
    }

    @Override
    public PaymentRecord createPayment(PaymentRecord payment) {
        jdbc.update(
                """
                INSERT INTO payments (id, order_id, method, external_id, status, amount_cents, pix_qr_code, pix_copy_paste, boleto_barcode, boleto_ticket_url, boleto_due_date)
                VALUES (:id, :orderId, :method, :externalId, :status, :amount, :qr, :copyPaste, :boletoBarcode, :boletoTicketUrl, :boletoDueDate)
                """,
                new MapSqlParameterSource()
                        .addValue("id", payment.id())
                        .addValue("orderId", payment.orderId())
                        .addValue("method", payment.method())
                        .addValue("externalId", payment.externalId())
                        .addValue("status", payment.status())
                        .addValue("amount", payment.amountCents())
                        .addValue("qr", payment.pixQrCode())
                        .addValue("copyPaste", payment.pixCopyPaste())
                        .addValue("boletoBarcode", payment.boletoBarcode())
                        .addValue("boletoTicketUrl", payment.boletoTicketUrl())
                        .addValue("boletoDueDate", payment.boletoDueDate()));
        return payment;
    }

    @Override
    public Optional<PaymentRecord> findPaymentByOrderId(UUID orderId) {
        return jdbc.query(
                        "SELECT * FROM payments WHERE order_id = :orderId ORDER BY created_at DESC LIMIT 1",
                        new MapSqlParameterSource("orderId", orderId),
                        (rs, rowNum) -> mapPayment(rs))
                .stream()
                .findFirst();
    }

    @Override
    public void updatePaymentStatus(UUID paymentId, String status, String externalId) {
        jdbc.update(
                """
                UPDATE payments SET status = :status, external_id = COALESCE(:externalId, external_id), updated_at = NOW()
                WHERE id = :id
                """,
                new MapSqlParameterSource()
                        .addValue("status", status)
                        .addValue("externalId", externalId)
                        .addValue("id", paymentId));
    }

    @Override
    public boolean webhookEventProcessed(String externalEventId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM payment_webhook_events WHERE external_event_id = :id AND processed = TRUE",
                new MapSqlParameterSource("id", externalEventId),
                Integer.class);
        return count != null && count > 0;
    }

    @Override
    public void saveWebhookEvent(String externalEventId, String payloadJson) {
        jdbc.update(
                """
                INSERT INTO payment_webhook_events (id, external_event_id, payload, processed)
                VALUES (:id, :externalId, CAST(:payload AS jsonb), FALSE)
                ON CONFLICT (external_event_id) DO NOTHING
                """,
                new MapSqlParameterSource()
                        .addValue("id", UUID.randomUUID())
                        .addValue("externalId", externalEventId)
                        .addValue("payload", payloadJson));
    }

    private void addTimeline(UUID orderId, String status, String message) {
        jdbc.update(
                """
                INSERT INTO order_status_history (id, order_id, status, message)
                VALUES (:id, :orderId, :status, :message)
                """,
                new MapSqlParameterSource()
                        .addValue("id", UUID.randomUUID())
                        .addValue("orderId", orderId)
                        .addValue("status", status)
                        .addValue("message", message));
    }

    private List<OrderRecord> findOrders(String where, MapSqlParameterSource params) {
        return jdbc.query(
                "SELECT o.* FROM orders o WHERE " + where + " ORDER BY o.created_at DESC",
                params,
                (rs, rowNum) -> mapOrder(rs));
    }

    private OrderRecord mapOrder(ResultSet rs) throws SQLException {
        UUID orderId = rs.getObject("id", UUID.class);
        List<OrderItemRecord> items = jdbc.query(
                "SELECT * FROM order_items WHERE order_id = :orderId",
                new MapSqlParameterSource("orderId", orderId),
                (irs, rowNum) -> new OrderItemRecord(
                        irs.getObject("id", UUID.class),
                        irs.getObject("product_id", UUID.class),
                        irs.getObject("variant_id", UUID.class),
                        irs.getString("product_name"),
                        irs.getInt("quantity"),
                        irs.getLong("unit_price_cents")));
        List<OrderTimelineRecord> timeline = jdbc.query(
                "SELECT * FROM order_status_history WHERE order_id = :orderId ORDER BY occurred_at",
                new MapSqlParameterSource("orderId", orderId),
                (trs, rowNum) -> new OrderTimelineRecord(
                        trs.getString("status"),
                        trs.getString("message"),
                        trs.getTimestamp("occurred_at").toInstant()));
        Timestamp paidAt = rs.getTimestamp("paid_at");
        Timestamp createdAt = rs.getTimestamp("created_at");
        return new OrderRecord(
                orderId,
                rs.getObject("customer_id", UUID.class),
                rs.getObject("cart_id", UUID.class),
                rs.getObject("address_id", UUID.class),
                OrderStatus.valueOf(rs.getString("status")),
                rs.getLong("subtotal_cents"),
                rs.getLong("shipping_cents"),
                rs.getLong("total_cents"),
                rs.getString("shipping_code"),
                rs.getString("tracking_code"),
                createdAt.toInstant(),
                paidAt != null ? paidAt.toInstant() : null,
                items,
                timeline);
    }

    private PaymentRecord mapPayment(ResultSet rs) throws SQLException {
        return new PaymentRecord(
                rs.getObject("id", UUID.class),
                rs.getObject("order_id", UUID.class),
                rs.getString("method"),
                rs.getString("external_id"),
                rs.getString("status"),
                rs.getLong("amount_cents"),
                rs.getString("pix_qr_code"),
                rs.getString("pix_copy_paste"),
                rs.getString("boleto_barcode"),
                rs.getString("boleto_ticket_url"),
                rs.getDate("boleto_due_date") != null ? rs.getDate("boleto_due_date").toLocalDate().toString() : null,
                rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant());
    }
}
