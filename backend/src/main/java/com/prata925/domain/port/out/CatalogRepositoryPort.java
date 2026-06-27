package com.prata925.domain.port.out;

import com.prata925.domain.model.CollectionRecord;
import com.prata925.domain.model.ProductRecord;
import com.prata925.domain.model.SupplierProduct;
import com.prata925.domain.model.SyncRunRecord;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CatalogRepositoryPort {
    List<CollectionRecord> findAllCollections();

    List<ProductRecord> findProductsByCollection(String slug, BigDecimal minPrice, BigDecimal maxPrice, boolean availableOnly);

    Optional<ProductRecord> findBySlug(String slug);

    List<ProductRecord> search(String query, int limit);

    List<ProductRecord> findRecommendations(String slug, int limit);

    Optional<ProductRecord> findById(UUID id);

    int countLowStockProducts(int threshold);

    UUID findSupplierIdByCode(String code);

    void upsertSupplierProduct(UUID supplierId, SupplierProduct product, long priceCents);

    SyncRunRecord startSyncRun(UUID supplierId);

    void finishSyncRun(UUID runId, String status, int productsSynced, String message);

    Optional<SyncRunRecord> findLatestSyncRun(UUID supplierId);
}
