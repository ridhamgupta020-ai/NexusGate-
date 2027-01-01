package com.nexusgate.gateway.filter;

import tools.jackson.databind.ObjectMapper;
import com.nexusgate.gateway.model.ErrorResponse;
import java.time.Duration;
import java.time.Instant;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Component
public class CircuitBreakerFilter implements GlobalFilter,Ordered {
    private final ReactiveCircuitBreakerFactory<?,?> factory;private final ObjectMapper mapper;
    public CircuitBreakerFilter(ReactiveCircuitBreakerFactory<?,?> factory,ObjectMapper mapper){this.factory=factory;this.mapper=mapper;}
    @Override public int getOrder(){return -60;}
    @Override public Mono<Void> filter(ServerWebExchange exchange,GatewayFilterChain chain){
        Route route=exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);if(route==null)return chain.filter(exchange);
        // A Mono<Void> has no success value. Use a value-bearing publisher so the
        // circuit-breaker adapter can distinguish a completed proxy request from
        // an upstream transport error consistently across reactive implementations.
        Mono<Boolean> upstream=Mono.defer(()->{
            // NettyRoutingFilter marks an exchange routed before opening its socket.
            // A retry must clear that marker or the next subscription short-circuits
            // routing and completes with the response's default 200 status.
            exchange.getAttributes().remove(ServerWebExchangeUtils.GATEWAY_ALREADY_ROUTED_ATTR);
            return chain.filter(exchange).thenReturn(Boolean.TRUE);
        });
        HttpMethod method=exchange.getRequest().getMethod();
        if(HttpMethod.GET.equals(method)||HttpMethod.HEAD.equals(method))upstream=upstream.retryWhen(Retry.backoff(1,Duration.ofMillis(100)).maxBackoff(Duration.ofMillis(250)));
        return factory.create(route.getId()).run(upstream,error->fallback(exchange).thenReturn(Boolean.FALSE)).then();
    }
    private Mono<Void> fallback(ServerWebExchange exchange){
        if(exchange.getResponse().isCommitted())return Mono.error(new IllegalStateException("Upstream failed after response was committed"));
        try{HttpStatus status=HttpStatus.SERVICE_UNAVAILABLE;ErrorResponse body=new ErrorResponse(Instant.now(),status.value(),"UPSTREAM_UNAVAILABLE","The upstream service is temporarily unavailable",exchange.getResponse().getHeaders().getFirst(CorrelationIdFilter.HEADER));byte[] bytes=mapper.writeValueAsBytes(body);exchange.getResponse().setStatusCode(status);exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);DataBuffer buffer=exchange.getResponse().bufferFactory().wrap(bytes);return exchange.getResponse().writeWith(Mono.just(buffer));}catch(Exception e){return Mono.error(e);}
    }
}
