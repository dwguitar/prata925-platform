package com.prata925.domain.model;

import java.time.Instant;
import java.util.UUID;

public record SyncRunRecord(
        UUID id,
        String status,
        int productsSynced,
        String message,
        Instant startedAt,
        Instant finishedAt) {}
