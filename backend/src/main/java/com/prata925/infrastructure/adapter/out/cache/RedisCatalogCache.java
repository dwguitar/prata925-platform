package com.prata925.infrastructure.adapter.out.cache;

import com.prata925.domain.model.ProductRecord;
import com.prata925.domain.port.out.CatalogRepositoryPort;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class RedisCatalogCache {

    private static final String COLLECTION_KEY_PREFIX = "catalog:collection:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final CatalogRepositoryPort catalogRepository;

    public RedisCatalogCache(RedisTemplate<String, Object> redisTemplate, CatalogRepositoryPort catalogRepository) {
        this.redisTemplate = redisTemplate;
        this.catalogRepository = catalogRepository;
    }

    @Cacheable(cacheNames = "collections", key = "'all'")
    public List<com.prata925.domain.model.CollectionRecord> listCollections() {
        return catalogRepository.findAllCollections();
    }

    @SuppressWarnings("unchecked")
    public List<ProductRecord> listProductsByCollection(
            String slug, BigDecimal minPrice, BigDecimal maxPrice, boolean availableOnly) {
        String key = COLLECTION_KEY_PREFIX + slug + ":" + minPrice + ":" + maxPrice + ":" + availableOnly;
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached instanceof List<?> list && !list.isEmpty() && list.getFirst() instanceof ProductRecord) {
            return (List<ProductRecord>) cached;
        }
        List<ProductRecord> products =
                catalogRepository.findProductsByCollection(slug, minPrice, maxPrice, availableOnly);
        redisTemplate.opsForValue().set(key, products, Duration.ofMinutes(10));
        return products;
    }

    @CacheEvict(cacheNames = "collections", allEntries = true)
    public void evictAll() {
        redisTemplate.keys(COLLECTION_KEY_PREFIX + "*").forEach(redisTemplate::delete);
    }
}
