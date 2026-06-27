package com.prata925.domain.model;

import java.util.UUID;

public record CartItemRecord(
        UUID itemId,
        UUID productId,
        String productName,
        UUID variantId,
        int quantity,
        long unitPriceCents,
        String imageUrl) {}
