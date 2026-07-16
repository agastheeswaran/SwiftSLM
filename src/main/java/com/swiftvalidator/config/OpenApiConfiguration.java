package com.swiftvalidator.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    OpenAPI swiftValidatorOpenApi() {
        return new OpenAPI().info(new Info()
                .title("SWIFT Intelligent Message Validator")
                .version("0.1.0")
                .description("Deterministic-first SWIFT validation APIs with governed AI assistance."));
    }
}
