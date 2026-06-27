package com.prata925.infrastructure.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    Counter http5xxCounter(MeterRegistry registry) {
        return Counter.builder("prata925.http.server.5xx").register(registry);
    }

    @Bean
    Counter httpTotalCounter(MeterRegistry registry) {
        return Counter.builder("prata925.http.server.requests").register(registry);
    }

    @Bean
    Counter ordersCreatedCounter(MeterRegistry registry) {
        return Counter.builder("prata925.orders.created").register(registry);
    }

    @Bean
    Counter catalogSyncCounter(MeterRegistry registry) {
        return Counter.builder("prata925.catalog.sync").register(registry);
    }
}
