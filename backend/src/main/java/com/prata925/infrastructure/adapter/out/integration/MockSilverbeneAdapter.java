package com.prata925.infrastructure.adapter.out.integration;

import com.prata925.domain.model.SupplierProduct;
import com.prata925.domain.port.out.SilverbeneCatalogPort;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.silverbene", name = "mock-enabled", havingValue = "true", matchIfMissing = true)
public class MockSilverbeneAdapter implements SilverbeneCatalogPort {

    @Override
    public List<SupplierProduct> fetchCatalog() {
        return List.of(
                new SupplierProduct(
                        "SB-MOCK-001",
                        "Anel Recife Minimal",
                        "Anel em prata 925 com acabamento fosco inspirado no Marco Zero.",
                        4500,
                        12,
                        "https://placehold.co/600x600/eab308/05160c?text=Anel",
                        "nordestina-chic"),
                new SupplierProduct(
                        "SB-MOCK-002",
                        "Pulseira Marésia",
                        "Pulseira náutica em prata 925 para o lifestyle costeiro.",
                        7000,
                        8,
                        "https://placehold.co/600x600/eab308/05160c?text=Pulseira",
                        "mar-conexao"),
                new SupplierProduct(
                        "SB-MOCK-003",
                        "Pingente Fé Contemporâneo",
                        "Pingente religioso em prata 925 certificada.",
                        3800,
                        15,
                        "https://placehold.co/600x600/eab308/05160c?text=Pingente",
                        "fe-tradicao"));
    }
}
