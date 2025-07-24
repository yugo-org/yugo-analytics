package com.yugo.admin.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI yugoAdminAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Yugo Admin API")
                        .description("Aggregates data from all Yugo services")
                        .version("1.0"));
    }
}
