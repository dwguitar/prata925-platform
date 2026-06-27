package com.prata925.infrastructure.adapter.out.cache;

import com.prata925.domain.port.out.StockReservationPort;
import java.time.Duration;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class RedisStockReservationAdapter implements StockReservationPort {

    private static final Duration DEFAULT_TTL = Duration.ofMinutes(15);

    private final StringRedisTemplate redis;

    public RedisStockReservationAdapter(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void reserve(UUID productId, UUID variantId, UUID cartId, int quantity, long ttlMinutes) {
        String key = reservationKey(productId, variantId, cartId);
        redis.opsForValue().set(key, String.valueOf(quantity), Duration.ofMinutes(ttlMinutes > 0 ? ttlMinutes : DEFAULT_TTL.toMinutes()));
        String aggregateKey = aggregateKey(productId, variantId);
        redis.opsForValue().increment(aggregateKey, quantity);
        redis.expire(aggregateKey, DEFAULT_TTL);
    }

    @Override
    public void release(UUID productId, UUID variantId, UUID cartId, int quantity) {
        String key = reservationKey(productId, variantId, cartId);
        redis.delete(key);
        String aggregateKey = aggregateKey(productId, variantId);
        Long current = redis.opsForValue().increment(aggregateKey, -quantity);
        if (current != null && current <= 0) {
            redis.delete(aggregateKey);
        }
    }

    @Override
    public int reservedQuantity(UUID productId, UUID variantId) {
        String value = redis.opsForValue().get(aggregateKey(productId, variantId));
        return value != null ? Integer.parseInt(value) : 0;
    }

    @Override
    public int availableStock(int dbStock, UUID productId, UUID variantId) {
        return Math.max(0, dbStock - reservedQuantity(productId, variantId));
    }

    private String reservationKey(UUID productId, UUID variantId, UUID cartId) {
        return "stock:reserve:" + productId + ":" + (variantId != null ? variantId : "none") + ":" + cartId;
    }

    private String aggregateKey(UUID productId, UUID variantId) {
        return "stock:reserved:" + productId + ":" + (variantId != null ? variantId : "none");
    }
}
