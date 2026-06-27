package com.prata925.infrastructure.adapter.out.persistence.postgres;

import com.prata925.domain.model.CartItemRecord;
import com.prata925.domain.model.CartRecord;
import com.prata925.domain.port.out.CartRepositoryPort;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCartRepository implements CartRepositoryPort {

    private final NamedParameterJdbcTemplate jdbc;

    public JdbcCartRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<CartRecord> findByGuestToken(String guestToken) {
        return findCart("guest_token = :token", new MapSqlParameterSource("token", guestToken));
    }

    @Override
    public Optional<CartRecord> findByCustomerId(UUID customerId) {
        return findCart("customer_id = :customerId", new MapSqlParameterSource("customerId", customerId));
    }

    @Override
    public Optional<CartRecord> findById(UUID cartId) {
        return findCart("id = :id", new MapSqlParameterSource("id", cartId));
    }

    @Override
    public CartRecord createGuestCart(String guestToken) {
        UUID id = UUID.randomUUID();
        jdbc.update(
                "INSERT INTO carts (id, guest_token) VALUES (:id, :token)",
                new MapSqlParameterSource().addValue("id", id).addValue("token", guestToken));
        return new CartRecord(id, null, guestToken, List.of());
    }

    @Override
    public CartRecord createCustomerCart(UUID customerId) {
        UUID id = UUID.randomUUID();
        jdbc.update(
                "INSERT INTO carts (id, customer_id) VALUES (:id, :customerId)",
                new MapSqlParameterSource().addValue("id", id).addValue("customerId", customerId));
        return new CartRecord(id, customerId, null, List.of());
    }

    @Override
    public CartRecord loadCartWithItems(UUID cartId) {
        return findById(cartId).orElseThrow();
    }

    @Override
    public CartItemRecord addItem(
            UUID cartId,
            UUID productId,
            UUID variantId,
            int quantity,
            long unitPriceCents,
            String productName,
            String imageUrl) {
        UUID itemId = UUID.randomUUID();
        jdbc.update(
                """
                INSERT INTO cart_items (id, cart_id, product_id, variant_id, quantity, unit_price_cents)
                VALUES (:id, :cartId, :productId, :variantId, :quantity, :unitPrice)
                """,
                new MapSqlParameterSource()
                        .addValue("id", itemId)
                        .addValue("cartId", cartId)
                        .addValue("productId", productId)
                        .addValue("variantId", variantId)
                        .addValue("quantity", quantity)
                        .addValue("unitPrice", unitPriceCents));
        jdbc.update(
                "UPDATE carts SET updated_at = NOW() WHERE id = :id",
                new MapSqlParameterSource("id", cartId));
        return new CartItemRecord(itemId, productId, productName, variantId, quantity, unitPriceCents, imageUrl);
    }

    @Override
    public void updateItemQuantity(UUID itemId, int quantity) {
        jdbc.update(
                "UPDATE cart_items SET quantity = :quantity WHERE id = :id",
                new MapSqlParameterSource().addValue("quantity", quantity).addValue("id", itemId));
    }

    @Override
    public void removeItem(UUID itemId) {
        jdbc.update("DELETE FROM cart_items WHERE id = :id", new MapSqlParameterSource("id", itemId));
    }

    @Override
    public void clearCart(UUID cartId) {
        jdbc.update("DELETE FROM cart_items WHERE cart_id = :id", new MapSqlParameterSource("id", cartId));
    }

    @Override
    public void linkCartToCustomer(UUID cartId, UUID customerId) {
        jdbc.update(
                "UPDATE carts SET customer_id = :customerId, guest_token = NULL, updated_at = NOW() WHERE id = :id",
                new MapSqlParameterSource().addValue("customerId", customerId).addValue("id", cartId));
    }

    private Optional<CartRecord> findCart(String where, MapSqlParameterSource params) {
        List<CartRecord> carts = jdbc.query(
                "SELECT * FROM carts WHERE " + where + " ORDER BY updated_at DESC LIMIT 1",
                params,
                (rs, rowNum) -> mapCart(rs));
        return carts.stream().findFirst();
    }

    private CartRecord mapCart(ResultSet rs) throws SQLException {
        UUID cartId = rs.getObject("id", UUID.class);
        List<CartItemRecord> items = jdbc.query(
                """
                SELECT ci.*, p.name AS product_name,
                       (SELECT url FROM product_images pi WHERE pi.product_id = ci.product_id ORDER BY sort_order LIMIT 1) AS image_url
                FROM cart_items ci
                JOIN products p ON p.id = ci.product_id
                WHERE ci.cart_id = :cartId
                """,
                new MapSqlParameterSource("cartId", cartId),
                (irs, rowNum) -> new CartItemRecord(
                        irs.getObject("id", UUID.class),
                        irs.getObject("product_id", UUID.class),
                        irs.getString("product_name"),
                        irs.getObject("variant_id", UUID.class),
                        irs.getInt("quantity"),
                        irs.getLong("unit_price_cents"),
                        irs.getString("image_url")));
        return new CartRecord(
                cartId,
                rs.getObject("customer_id", UUID.class),
                rs.getString("guest_token"),
                items);
    }
}
