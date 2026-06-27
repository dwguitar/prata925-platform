package com.prata925.domain.model;

import java.util.UUID;

public record OrderItemRecord(
        UUID id,
        UUID productId,
        UUID variantId,
        String productName,
        int quantity,
        long unitPriceCents) {}
