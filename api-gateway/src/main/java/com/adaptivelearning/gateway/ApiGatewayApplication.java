package com.adaptivelearning.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth", r -> r.path("/api/auth/**")
                        .uri("http://localhost:8081"))
                .route("user-management", r -> r.path("/api/users/**")
                        .uri("http://localhost:8081"))
                .route("learning-content", r -> r.path("/api/content/**")
                        .uri("http://localhost:8082"))
                .route("progress-tracking", r -> r.path("/api/progress/**")
                        .uri("http://localhost:8083"))
                .route("ai-services", r -> r.path("/api/ai/**")
                        .uri("http://localhost:8000"))
                .build();
    }
}