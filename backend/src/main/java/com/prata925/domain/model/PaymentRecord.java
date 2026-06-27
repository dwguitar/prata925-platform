package com.prata925.domain.model;

import java.time.Instant;
import java.util.UUID;

public record PaymentRecord(
        UUID id,
        UUID orderId,
        String method,
        String externalId,
        String status,
        long amountCents,
        String pixQrCode,
        String pixCopyPaste,
        Instant createdAt,
        Instant updatedAt) {}
