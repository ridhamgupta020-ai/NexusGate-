package com.nexusgate.gateway.cache;

import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.util.*;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import reactor.core.publisher.Mono;

@Service
public class CacheService {
    private final ReactiveStringRedisTemplate redis;private final ObjectMapper mapper;private final MeterRegistry metrics;
    public CacheService(ReactiveStringRedisTemplate redis,ObjectMapper mapper,MeterRegistry metrics){this.redis=redis;this.mapper=mapper;this.metrics=metrics;}
    public Mono<CachedResponse> get(String key){return redis.opsForValue().get(key).flatMap(value->{try{CachedResponse response=mapper.readValue(value,CachedResponse.class);metrics.counter("nexusgate.gateway.cache","result","hit").increment();return Mono.just(response);}catch(Exception e){return redis.delete(key).then(Mono.empty());}}).switchIfEmpty(Mono.defer(()->{metrics.counter("nexusgate.gateway.cache","result","miss").increment();return Mono.empty();}));}
    public Mono<Boolean> put(String key,int status,Map<String,List<String>> headers,byte[] body,Duration ttl){try{return redis.opsForValue().set(key,mapper.writeValueAsString(new CachedResponse(status,headers,body)),ttl);}catch(Exception e){return Mono.error(e);}}
    public record CachedResponse(int status,Map<String,List<String>> headers,byte[] body){}
}
