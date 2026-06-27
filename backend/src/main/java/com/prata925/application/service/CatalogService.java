package com.prata925.application.service;

import com.prata925.domain.exception.NotFoundException;
import com.prata925.domain.model.CollectionRecord;
import com.prata925.domain.model.ProductRecord;
import com.prata925.domain.port.out.CatalogRepositoryPort;
import com.prata925.infrastructure.adapter.in.web.dto.CollectionSummary;
import com.prata925.infrastructure.adapter.in.web.dto.ProductDetail;
import com.prata925.infrastructure.adapter.in.web.dto.ProductSummary;
import com.prata925.infrastructure.adapter.out.cache.RedisCatalogCache;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {

    private final CatalogRepositoryPort catalogRepository;
    private final RedisCatalogCache catalogCache;

    public CatalogService(CatalogRepositoryPort catalogRepository, RedisCatalogCache catalogCache) {
        this.catalogRepository = catalogRepository;
        this.catalogCache = catalogCache;
    }

    public List<CollectionSummary> listCollections() {
        return catalogCache.listCollections().stream().map(DtoMapper::toCollectionSummary).toList();
    }

    public List<ProductSummary> listProductsByCollection(
            String slug, BigDecimal minPrice, BigDecimal maxPrice, Boolean availableOnly) {
        boolean available = availableOnly == null || availableOnly;
        return catalogCache.listProductsByCollection(slug, minPrice, maxPrice, available).stream()
                .map(DtoMapper::toProductSummary)
                .toList();
    }

    public ProductDetail getProduct(String slug) {
        ProductRecord product = catalogRepository
                .findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Produto não encontrado"));
        return DtoMapper.toProductDetail(product);
    }
}
