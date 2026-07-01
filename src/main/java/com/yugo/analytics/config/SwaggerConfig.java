package com.yugo.analytics.config;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Value("${api.gateway-url:https://api.yugoo.online}")
    private String gatewayUrl;

    @Bean
    public OpenAPI yugoAdminAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Yugo Admin API")
                        .description("Admin dashboard aggregation. All endpoints require ADMIN role.")
                        .version("v1"))
                .addServersItem(new Server().url(gatewayUrl).description("Gateway"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP)
                                .scheme("bearer").bearerFormat("JWT")));
    }
}
