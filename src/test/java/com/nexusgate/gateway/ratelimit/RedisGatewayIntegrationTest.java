package com.nexusgate.gateway.ratelimit;

import static org.junit.jupiter.api.Assertions.*;
import com.nexusgate.gateway.cache.CacheService;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker=true)
@SpringBootTest(properties="nexusgate.rate-limit.enabled=false")
class RedisGatewayIntegrationTest {
    @Container static final GenericContainer REDIS=new GenericContainer("redis:7.4-alpine").withExposedPorts(6379);
    @DynamicPropertySource static void redis(DynamicPropertyRegistry p){p.add("spring.data.redis.host",REDIS::getHost);p.add("spring.data.redis.port",()->REDIS.getMappedPort(6379));}
    @Autowired RateLimiterService limiter;
    @Autowired CacheService cache;
    @Test void tokenBucketAtomicallyDeniesWhenCapacityIsExhausted(){
        String key="test:bucket:"+java.util.UUID.randomUUID();
        assertTrue(limiter.consume(key,1,1,60_000).block().allowed());
        RateLimiterService.Decision second=limiter.consume(key,1,1,60_000).block();
        assertFalse(second.allowed());assertTrue(second.retryAfterMillis()>0);
    }
    @Test void redisCacheRoundTripsResponseBytesAndHeaders(){
        String key="test:cache:"+java.util.UUID.randomUUID();byte[] body="payload".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        cache.put(key,200,Map.of("Content-Type",List.of("text/plain")),body,Duration.ofMinutes(1)).block();
        var hit=cache.get(key).block();assertEquals(200,hit.status());assertArrayEquals(body,hit.body());assertEquals("text/plain",hit.headers().get("Content-Type").getFirst());
    }
}
