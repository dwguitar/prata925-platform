package com.prata925.infrastructure.adapter.out.integration;

import com.prata925.domain.model.SupplierProduct;
import com.prata925.domain.port.out.SilverbeneCatalogPort;
import com.prata925.infrastructure.config.AppProperties;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@ConditionalOnProperty(prefix = "app.silverbene", name = "mock-enabled", havingValue = "false")
public class SilverbeneWebClientAdapter implements SilverbeneCatalogPort {

    private static final Logger log = LoggerFactory.getLogger(SilverbeneWebClientAdapter.class);

    private final WebClient webClient;

    public SilverbeneWebClientAdapter(WebClient.Builder webClientBuilder, AppProperties appProperties) {
        this.webClient = webClientBuilder
                .baseUrl(appProperties.silverbene().baseUrl())
                .defaultHeader("Authorization", "Bearer " + appProperties.silverbene().apiKey())
                .build();
    }

    @Override
    @Retry(name = "silverbene")
    @CircuitBreaker(name = "silverbene", fallbackMethod = "fallbackCatalog")
    public List<SupplierProduct> fetchCatalog() {
        return webClient
                .get()
                .uri("/v1/products")
                .retrieve()
                .bodyToFlux(SupplierProduct.class)
                .collectList()
                .block();
    }

    @SuppressWarnings("unused")
    private List<SupplierProduct> fallbackCatalog(Throwable throwable) {
        log.warn("Silverbene catalog fallback: {}", throwable.getMessage());
        return Collections.emptyList();
    }
}
