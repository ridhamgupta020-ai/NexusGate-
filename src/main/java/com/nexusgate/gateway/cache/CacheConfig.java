package com.nexusgate.gateway.cache;

import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheConfig {
    // Only route metadata can opt public GET requests into the Redis response cache.
}
