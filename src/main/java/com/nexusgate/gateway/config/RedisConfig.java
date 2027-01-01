package com.nexusgate.gateway.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class RedisConfig {

    @Bean
    WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
    // Reactive Redis clients are auto-configured from spring.data.redis.*.
    // Protected routes fail closed when Redis is unavailable.
}
