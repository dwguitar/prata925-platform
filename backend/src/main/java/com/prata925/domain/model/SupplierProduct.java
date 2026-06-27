package com.prata925.domain.model;

public record SupplierProduct(
        String supplierSku,
        String name,
        String description,
        long costCents,
        int stock,
        String imageUrl,
        String collectionSlug) {}
