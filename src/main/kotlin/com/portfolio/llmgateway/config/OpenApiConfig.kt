package com.portfolio.llmgateway.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {
    @Bean
    fun openApi(): OpenAPI =
        OpenAPI()
            .info(
                Info()
                    .title("Semantic Caching & Rate-Limiting LLM Gateway API")
                    .description("Tenant management, semantic caching, rate limiting, fallback routing, and cost analytics.")
                    .version("1.0.0"),
            )
            .components(
                Components().addSecuritySchemes(
                    "X-API-Key",
                    SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .`in`(SecurityScheme.In.HEADER)
                        .name("X-API-Key")
                        .description("Tenant API key returned by the create tenant endpoint."),
                ),
            )
}
