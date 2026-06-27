package com.prata925.infrastructure.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.slf4j.MDC;
import reactor.core.publisher.Mono;

@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class WebClientConfig {

    @Bean
    WebClient.Builder webClientBuilder() {
        return WebClient.builder().filter(webClientCorrelationIdFilter());
    }

    @Bean
    ExchangeFilterFunction webClientCorrelationIdFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            String correlationId = MDC.get("correlationId");
            if (correlationId == null || correlationId.isBlank()) {
                correlationId = java.util.UUID.randomUUID().toString();
            }
            ClientRequest filtered = ClientRequest.from(request)
                    .header("X-Correlation-Id", correlationId)
                    .build();
            return Mono.just(filtered);
        });
    }
}
