package com.nexusgate.gateway.filter;

import tools.jackson.databind.ObjectMapper;
import com.nexusgate.gateway.model.ErrorResponse;
import com.nexusgate.gateway.ratelimit.RateLimiterService;
import java.time.Instant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class RateLimitFilter implements GlobalFilter, Ordered {
    private final RateLimiterService limiter;private final ObjectMapper mapper;private final int capacity;private final int refill;private final long period;private final boolean enabled;
    public RateLimitFilter(RateLimiterService limiter,ObjectMapper mapper,
      @Value("${nexusgate.rate-limit.default-capacity:120}")int capacity,
      @Value("${nexusgate.rate-limit.default-refill-tokens:120}")int refill,
      @Value("${nexusgate.rate-limit.default-refill-period-ms:60000}")long period,
      @Value("${nexusgate.rate-limit.enabled:true}")boolean enabled){this.limiter=limiter;this.mapper=mapper;this.capacity=capacity;this.refill=refill;this.period=period;this.enabled=enabled;}
    @Override public int getOrder(){return -80;}
    @Override public Mono<Void> filter(ServerWebExchange exchange,GatewayFilterChain chain){
        Route route=exchange.getAttribute(org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);if(route==null||!enabled)return chain.filter(exchange);
        Map<String,Object> metadata=route.getMetadata();int max=number(metadata.get("rateLimitCapacity"),capacity);int rate=number(metadata.get("rateLimitRefill"),refill);long interval=longNumber(metadata.get("rateLimitPeriodMs"),period);
        String routeId=route.getId().replaceAll("[^A-Za-z0-9._-]","_");String principal=exchange.getRequest().getHeaders().getFirst("X-API-Key-Id");if(principal==null)principal=exchange.getRequest().getHeaders().getFirst("X-Authenticated-User");if(principal==null)principal=exchange.getRequest().getRemoteAddress()==null?"unknown":exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
        String key="nexusgate:rate:"+routeId+":"+principal;
        return limiter.consume(key,max,rate,interval).flatMap(decision->{
            exchange.getResponse().getHeaders().set("X-RateLimit-Limit",Integer.toString(max));exchange.getResponse().getHeaders().set("X-RateLimit-Remaining",Long.toString(decision.remaining()));
            if(decision.allowed())return chain.filter(exchange);
            exchange.getResponse().getHeaders().set("Retry-After",Long.toString(decision.retryAfterSeconds()));return fail(exchange,HttpStatus.TOO_MANY_REQUESTS,"RATE_LIMITED","Request limit exceeded");
        }).onErrorResume(error->fail(exchange,HttpStatus.SERVICE_UNAVAILABLE,"RATE_LIMIT_UNAVAILABLE","Rate limit service is temporarily unavailable"));
    }
    private int number(Object v,int d){return v instanceof Number n&&n.intValue()>0?n.intValue():d;}private long longNumber(Object v,long d){return v instanceof Number n&&n.longValue()>0?n.longValue():d;}
    private Mono<Void> fail(ServerWebExchange e,HttpStatus s,String code,String message){try{var body=new ErrorResponse(Instant.now(),s.value(),code,message,e.getResponse().getHeaders().getFirst(CorrelationIdFilter.HEADER));byte[] bytes=mapper.writeValueAsBytes(body);e.getResponse().setStatusCode(s);e.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);DataBuffer data=e.getResponse().bufferFactory().wrap(bytes);return e.getResponse().writeWith(Mono.just(data));}catch(Exception ex){return Mono.error(ex);}}
}
