package com.prata925.domain.model;

import java.util.UUID;

public record ProductVariantRecord(UUID id, String sku, String label, Long priceCents, int stock) {}
