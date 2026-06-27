package com.prata925.domain.port.out;

import java.util.UUID;

public interface StockReservationPort {
    void reserve(UUID productId, UUID variantId, UUID cartId, int quantity, long ttlMinutes);

    void release(UUID productId, UUID variantId, UUID cartId, int quantity);

    int reservedQuantity(UUID productId, UUID variantId);

    int availableStock(int dbStock, UUID productId, UUID variantId);
}
