package com.prata925.application.service;

import com.prata925.domain.port.out.CatalogRepositoryPort;
import com.prata925.infrastructure.adapter.in.web.dto.ProductSummary;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RecommendationService {

    private final CatalogRepositoryPort catalogRepository;

    public RecommendationService(CatalogRepositoryPort catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    public List<ProductSummary> recommend(String slug) {
        catalogRepository.findBySlug(slug).orElseThrow(() -> new com.prata925.domain.exception.NotFoundException("Produto não encontrado"));
        return catalogRepository.findRecommendations(slug, 6).stream()
                .map(DtoMapper::toProductSummary)
                .toList();
    }
}
