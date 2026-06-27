package com.prata925.domain.port.out;

import com.prata925.domain.model.CartItemRecord;
import com.prata925.domain.model.CartRecord;
import java.util.Optional;
import java.util.UUID;

public interface CartRepositoryPort {
    Optional<CartRecord> findByGuestToken(String guestToken);

    Optional<CartRecord> findByCustomerId(UUID customerId);

    Optional<CartRecord> findById(UUID cartId);

    CartRecord createGuestCart(String guestToken);

    CartRecord createCustomerCart(UUID customerId);

    CartRecord loadCartWithItems(UUID cartId);

    CartItemRecord addItem(UUID cartId, UUID productId, UUID variantId, int quantity, long unitPriceCents, String productName, String imageUrl);

    void updateItemQuantity(UUID itemId, int quantity);

    void removeItem(UUID itemId);

    void clearCart(UUID cartId);

    void linkCartToCustomer(UUID cartId, UUID customerId);
}
