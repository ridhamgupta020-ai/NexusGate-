package com.nexusgate.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRouteConfig {

    @Bean
    RouteLocator staticRoutes(
            RouteLocatorBuilder builder,
            @Value("${nexusgate.upstreams.product:http://localhost:8081}") String productUri,
            @Value("${nexusgate.upstreams.user:http://localhost:8082}") String userUri,
            @Value("${nexusgate.upstreams.order:http://localhost:8083}") String orderUri) {
        return builder.routes()
                .route("products", route -> route.path("/api/products/**")
                        .filters(filters -> secureForwarding(filters).stripPrefix(1))
                        .uri(productUri))
                .route("users", route -> route.path("/api/users/**")
                        .filters(filters -> secureForwarding(filters).stripPrefix(1))
                        .uri(userUri))
                .route("orders", route -> route.path("/api/orders/**")
                        .filters(filters -> secureForwarding(filters).stripPrefix(1))
                        .uri(orderUri))
                .build();
    }

    private org.springframework.cloud.gateway.route.builder.GatewayFilterSpec secureForwarding(
            org.springframework.cloud.gateway.route.builder.GatewayFilterSpec filters) {
        return filters.addRequestHeader("X-NexusGate", "gateway");
    }
}
