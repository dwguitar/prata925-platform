package com.prata925.domain.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record OutboxEventRecord(UUID id, String eventType, Map<String, Object> payload, boolean published, Instant createdAt) {}
