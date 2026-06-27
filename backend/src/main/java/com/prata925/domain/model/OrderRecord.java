package com.prata925.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderRecord(
        UUID id,
        UUID customerId,
        UUID cartId,
        UUID addressId,
        OrderStatus status,
        long subtotalCents,
        long shippingCents,
        long totalCents,
        String shippingCode,
        String trackingCode,
        Instant createdAt,
        Instant paidAt,
        List<OrderItemRecord> items,
        List<OrderTimelineRecord> timeline) {}
