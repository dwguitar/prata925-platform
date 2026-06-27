package com.prata925.domain.model;

import java.util.List;
import java.util.UUID;

public record ProductRecord(
        UUID id,
        String slug,
        String name,
        String description,
        long priceCents,
        long costCents,
        int stock,
        boolean certification925,
        boolean active,
        String collectionSlug,
        String imageUrl,
        List<ProductVariantRecord> variants,
        List<String> images) {}
