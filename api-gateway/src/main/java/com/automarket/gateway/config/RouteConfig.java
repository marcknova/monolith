package com.automarket.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        // Obtener variables de entorno con valores por defecto
        String authServiceUrl = getEnv("AUTH_SERVICE_URL", "http://localhost:8081");
        String dealerServiceUrl = getEnv("DEALER_SERVICE_URL", "http://localhost:8082");
        String inventoryServiceUrl = getEnv("INVENTORY_SERVICE_URL", "http://localhost:8083");
        String leadServiceUrl = getEnv("LEAD_SERVICE_URL", "http://localhost:8084");

        return builder.routes()
                .route("auth-service", r -> r
                        .path("/api/v1/auth/**")
                        .uri(authServiceUrl))
                .route("dealer-service", r -> r
                        .path("/api/v1/dealers/**")
                        .uri(dealerServiceUrl))
                .route("inventory-service", r -> r
                        .path("/api/v1/vehicles/**")
                        .uri(inventoryServiceUrl))
                .route("lead-service", r -> r
                        .path("/api/v1/leads", "/api/v1/leads/**")
                        .uri(leadServiceUrl))
                .build();
    }

    private String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return value != null ? value : defaultValue;
    }
}