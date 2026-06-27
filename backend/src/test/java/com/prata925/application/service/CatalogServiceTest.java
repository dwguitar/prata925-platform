package com.prata925.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.prata925.domain.model.CollectionRecord;
import com.prata925.domain.model.ProductRecord;
import com.prata925.infrastructure.adapter.out.cache.RedisCatalogCache;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private com.prata925.domain.port.out.CatalogRepositoryPort catalogRepository;

    @Mock
    private RedisCatalogCache catalogCache;

    private CatalogService catalogService;

    @BeforeEach
    void setUp() {
        catalogService = new CatalogService(catalogRepository, catalogCache);
    }

    @Test
    void listCollectionsReturnsMappedSummaries() {
        when(catalogCache.listCollections())
                .thenReturn(List.of(new CollectionRecord("nordestina-chic", "Nordestina Chic", "Desc", null)));

        var result = catalogService.listCollections();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getSlug()).isEqualTo("nordestina-chic");
    }

    @Test
    void listProductsByCollectionUsesCache() {
        ProductRecord product = new ProductRecord(
                UUID.fromString("d0000001-0000-4000-8000-000000000001"),
                "colar-test",
                "Colar Test",
                "Desc",
                18000,
                6000,
                15,
                true,
                true,
                "nordestina-chic",
                null,
                List.of(),
                List.of());
        when(catalogCache.listProductsByCollection(eq("nordestina-chic"), any(), any(), eq(true)))
                .thenReturn(List.of(product));

        var result = catalogService.listProductsByCollection("nordestina-chic", null, null, true);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getPriceCents()).isEqualTo(18000L);
        assertThat(result.getFirst().getInStock()).isTrue();
    }
}
