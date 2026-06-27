package com.prata925.infrastructure.adapter.in.web;

import com.prata925.application.service.CatalogService;
import com.prata925.application.service.RecommendationService;
import com.prata925.infrastructure.adapter.in.web.api.CatalogApi;
import com.prata925.infrastructure.adapter.in.web.dto.CollectionSummary;
import com.prata925.infrastructure.adapter.in.web.dto.ProductDetail;
import com.prata925.infrastructure.adapter.in.web.dto.ProductSummary;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogController implements CatalogApi {

    private final CatalogService catalogService;
    private final RecommendationService recommendationService;

    public CatalogController(CatalogService catalogService, RecommendationService recommendationService) {
        this.catalogService = catalogService;
        this.recommendationService = recommendationService;
    }

    @Override
    public ResponseEntity<List<CollectionSummary>> listCollections() {
        return ResponseEntity.ok(catalogService.listCollections());
    }

    @Override
    public ResponseEntity<List<ProductSummary>> listProductsByCollection(
            String slug, BigDecimal minPrice, BigDecimal maxPrice, Boolean availableOnly) {
        return ResponseEntity.ok(catalogService.listProductsByCollection(slug, minPrice, maxPrice, availableOnly));
    }

    @Override
    public ResponseEntity<ProductDetail> getProduct(String slug) {
        return ResponseEntity.ok(catalogService.getProduct(slug));
    }

    @Override
    public ResponseEntity<List<ProductSummary>> getProductRecommendations(String slug) {
        return ResponseEntity.ok(recommendationService.recommend(slug));
    }
}
