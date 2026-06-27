package com.prata925.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Cors cors,
        Security security,
        Catalog catalog,
        Shipping shipping,
        Ops ops,
        Silverbene silverbene,
        Mercadopago mercadopago,
        Storage storage,
        Mail mail) {

    public record Cors(String allowedOrigins) {}

    public record Security(boolean enabled, Jwt jwt, Cookie cookie, RateLimit rateLimit) {
        public record Jwt(String secret) {}

        public record Cookie(
                String accessName,
                String refreshName,
                boolean secure,
                String sameSite,
                int accessExpirationMinutes,
                int refreshExpirationDays) {}

        public record RateLimit(int maxRequests, int windowSeconds) {
            public int maxRequestsOrDefault() {
                return maxRequests > 0 ? maxRequests : 10;
            }

            public int windowSecondsOrDefault() {
                return windowSeconds > 0 ? windowSeconds : 60;
            }
        }
    }

    public record Catalog(String syncCron) {}

    public record Shipping(String rmrZipPrefixes) {}

    public record Ops(int breakEvenOrders, long fixedCostCents) {}

    public record Silverbene(String baseUrl, String apiKey, boolean mockEnabled) {}

    public record Mercadopago(String accessToken, String webhookSecret, boolean mockEnabled) {}

    public record Storage(String endpoint, String bucket, String accessKey, String secretKey, String publicUrlPrefix) {}

    public record Mail(String from, String delivery) {}
}
