package com.nexusgate.gateway.monitoring;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Service
public class MetricsService {
    private static final Logger log=LoggerFactory.getLogger(MetricsService.class);
    private final MeterRegistry registry;private final WebClient client;private final String token;
    public MetricsService(MeterRegistry registry,WebClient.Builder builder,@Value("${nexusgate.control-plane-url:http://localhost:8090}")String baseUrl,@Value("${nexusgate.internal-token:}")String token){this.registry=registry;this.client=builder.baseUrl(baseUrl).build();this.token=token;}
    public void recordRequest(ServerWebExchange exchange,int status,long elapsedNanos){
        String method=exchange.getRequest().getMethod().name();String boundedMethod=method.matches("GET|POST|PUT|PATCH|DELETE|OPTIONS")?method:"OTHER";String family=(status/100)+"xx";
        registry.counter("nexusgate.gateway.requests","method",boundedMethod,"status",family).increment();
        Timer.builder("nexusgate.gateway.request.latency").description("Gateway request latency").publishPercentileHistogram().tag("method",boundedMethod).tag("status",family).register(registry).record(elapsedNanos,TimeUnit.NANOSECONDS);
        if(!token.isBlank()){
            org.springframework.cloud.gateway.route.Route route=exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);String routeId=route==null?"unmatched":route.getId();String correlation=exchange.getResponse().getHeaders().getFirst("X-Correlation-ID");
            client.post().uri("/internal/metrics").headers(h->h.setBearerAuth(token)).bodyValue(new MetricEvent(Instant.now(),routeId,boundedMethod,status,TimeUnit.NANOSECONDS.toMillis(elapsedNanos),correlation)).retrieve().toBodilessEntity().timeout(java.time.Duration.ofMillis(500)).onErrorResume(error->{log.debug("Analytics event could not be delivered: {}",error.getClass().getSimpleName());return Mono.empty();}).subscribe();
        }
    }
    private record MetricEvent(Instant occurredAt,String routeId,String method,int status,long durationMs,String correlationId){}
}
