package com.deepak.incidentclassifier.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Incident Classification System API")
                        .version("1.0")
                        .description("API for Document-to-Incident Classification with Hybrid Keyword/LLM logic"));
    }
}
