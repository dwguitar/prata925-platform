package com.prata925.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI prata925OpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Prata 925 E-Commerce API")
                        .description("API contract-first — loja de joias em prata 925")
                        .version("1.0.0"));
    }
}
