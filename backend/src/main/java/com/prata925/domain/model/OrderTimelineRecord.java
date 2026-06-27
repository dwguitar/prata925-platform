package com.prata925.domain.model;

import java.time.Instant;

public record OrderTimelineRecord(String status, String message, Instant occurredAt) {}
