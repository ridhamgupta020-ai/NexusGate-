package com.nexusgate.gateway.ratelimit;

import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class RateLimiterService {
    private static final String TOKEN_BUCKET = """
        local capacity = tonumber(ARGV[1])
        local refill = tonumber(ARGV[2])
        local period = tonumber(ARGV[3])
        local now = tonumber(ARGV[4])
        local state = redis.call('HMGET', KEYS[1], 'tokens', 'time')
        local tokens = tonumber(state[1])
        local last = tonumber(state[2])
        if tokens == nil then tokens = capacity end
        if last == nil then last = now end
        local elapsed = math.max(0, now - last)
        tokens = math.min(capacity, tokens + (elapsed * refill / period))
        local allowed = 0
        local retry = 0
        if tokens >= 1 then
          tokens = tokens - 1
          allowed = 1
        else
          retry = math.ceil((1 - tokens) * period / refill)
        end
        redis.call('HSET', KEYS[1], 'tokens', tokens, 'time', now)
        redis.call('PEXPIRE', KEYS[1], math.max(period * 2, 1000))
        return {allowed, math.floor(tokens), retry}
        """;
    private final ReactiveStringRedisTemplate redis;
    private final DefaultRedisScript<List> script = new DefaultRedisScript<>(TOKEN_BUCKET, List.class);

    public RateLimiterService(ReactiveStringRedisTemplate redis) { this.redis=redis; }

    public Mono<Decision> consume(String key,int capacity,int refillTokens,long refillPeriodMs) {
        long now=System.currentTimeMillis();
        return redis.execute(script,List.of(key),Integer.toString(capacity),Integer.toString(refillTokens),Long.toString(refillPeriodMs),Long.toString(now))
                .next().map(values->new Decision(number(values,0)==1,number(values,1),number(values,2)))
                .timeout(java.time.Duration.ofSeconds(1));
    }
    private long number(List values,int index){Object value=values.get(index);return value instanceof Number n?n.longValue():Long.parseLong(value.toString());}
    public record Decision(boolean allowed,long remaining,long retryAfterMillis) {
        public long retryAfterSeconds(){return Math.max(1,TimeUnit.MILLISECONDS.toSeconds(retryAfterMillis)+1);}
    }
}
