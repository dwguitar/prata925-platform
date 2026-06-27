package com.prata925.domain.model;

import java.time.Instant;
import java.util.UUID;

public record Customer(
        UUID id,
        String email,
        String passwordHash,
        String displayName,
        CustomerRole role,
        boolean emailVerified,
        String refreshTokenHash,
        Instant refreshTokenExpiresAt) {}
