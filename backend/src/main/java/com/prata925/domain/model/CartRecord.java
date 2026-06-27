package com.prata925.domain.model;

import java.util.List;
import java.util.UUID;

public record CartRecord(UUID id, UUID customerId, String guestToken, List<CartItemRecord> items) {}
