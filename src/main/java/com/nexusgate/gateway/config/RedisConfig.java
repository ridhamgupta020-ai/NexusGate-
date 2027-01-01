package com.nexusgate.gateway.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisConfig {
    // Reactive Redis clients are auto-configured from spring.data.redis.*.
    // Protected routes fail closed when Redis is unavailable.
}
