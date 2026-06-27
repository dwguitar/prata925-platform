package com.prata925;

import com.prata925.domain.model.CollectionRecord;
import com.prata925.domain.model.ProductRecord;
import com.prata925.domain.port.out.CatalogRepositoryPort;
import com.prata925.domain.port.out.StockReservationPort;
import com.prata925.infrastructure.adapter.out.cache.RedisCatalogCache;
import com.prata925.infrastructure.adapter.out.messaging.CatalogSyncProducer;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestInfrastructureConfig {

    @Bean
    @Primary
    StockReservationPort testStockReservationPort() {
        return new InMemoryStockReservationPort();
    }

    @Bean
    @Primary
    RedisCatalogCache testCatalogCache(CatalogRepositoryPort catalogRepository) {
        return new PassthroughCatalogCache(catalogRepository);
    }

    @Bean
    @Primary
    CatalogSyncProducer testCatalogSyncProducer() {
        return new CatalogSyncProducer(null) {
            @Override
            public void publishSyncRequested(String triggeredBy) {}
        };
    }

    static final class PassthroughCatalogCache extends RedisCatalogCache {
        private final CatalogRepositoryPort catalogRepository;

        PassthroughCatalogCache(CatalogRepositoryPort catalogRepository) {
            super(null, catalogRepository);
            this.catalogRepository = catalogRepository;
        }

        @Override
        public List<CollectionRecord> listCollections() {
            return catalogRepository.findAllCollections();
        }

        @Override
        public List<ProductRecord> listProductsByCollection(
                String slug, BigDecimal minPrice, BigDecimal maxPrice, boolean availableOnly) {
            return catalogRepository.findProductsByCollection(slug, minPrice, maxPrice, availableOnly);
        }

        @Override
        public void evictAll() {}
    }

    static final class InMemoryStockReservationPort implements StockReservationPort {
        private final ConcurrentHashMap<String, Integer> reserved = new ConcurrentHashMap<>();

        @Override
        public void reserve(UUID productId, UUID variantId, UUID cartId, int quantity, long ttlMinutes) {
            reserved.merge(key(productId, variantId), quantity, Integer::sum);
        }

        @Override
        public void release(UUID productId, UUID variantId, UUID cartId, int quantity) {
            reserved.computeIfPresent(key(productId, variantId), (k, v) -> Math.max(0, v - quantity));
        }

        @Override
        public int reservedQuantity(UUID productId, UUID variantId) {
            return reserved.getOrDefault(key(productId, variantId), 0);
        }

        @Override
        public int availableStock(int dbStock, UUID productId, UUID variantId) {
            return Math.max(0, dbStock - reservedQuantity(productId, variantId));
        }

        private String key(UUID productId, UUID variantId) {
            return productId + ":" + (variantId != null ? variantId : "none");
        }
    }
}
