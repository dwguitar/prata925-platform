package com.prata925.application.service;

import com.prata925.domain.port.out.CatalogRepositoryPort;
import com.prata925.infrastructure.adapter.in.web.dto.ProductSummary;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final CatalogRepositoryPort catalogRepository;

    public SearchService(CatalogRepositoryPort catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    public List<ProductSummary> search(String query, Integer limit) {
        int effectiveLimit = limit != null && limit > 0 ? Math.min(limit, 50) : 20;
        return catalogRepository.search(query, effectiveLimit).stream()
                .map(DtoMapper::toProductSummary)
                .toList();
    }
}
