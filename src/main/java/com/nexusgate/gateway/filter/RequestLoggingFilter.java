package com.nexusgate.gateway.filter;

import com.nexusgate.gateway.monitoring.MetricsService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class RequestLoggingFilter implements WebFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private final MetricsService metrics;

    public RequestLoggingFilter(MetricsService metrics) {
        this.metrics = metrics;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        long start = System.nanoTime();
        return chain.filter(exchange)
                .doFinally(signal -> {
                    long elapsed = System.nanoTime() - start;
                    int status = exchange.getResponse().getStatusCode() == null
                            ? HttpStatus.INTERNAL_SERVER_ERROR.value()
                            : exchange.getResponse().getStatusCode().value();
                    String method = exchange.getRequest().getMethod().name();
                    String id = exchange.getResponse().getHeaders().getFirst(CorrelationIdFilter.HEADER);
                    metrics.recordRequest(exchange, status, elapsed);
                    org.springframework.cloud.gateway.route.Route route=exchange.getAttribute(org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
                    log.info("gateway_request method={} path={} route={} status={} duration_ms={} correlation_id={}",
                            method, safePath(exchange), route==null?"unmatched":route.getId(), status,
                            TimeUnit.NANOSECONDS.toMillis(elapsed), id == null ? "-" : id);
                });
    }

    private String safePath(ServerWebExchange exchange) {
        String path = exchange.getRequest().getURI().getRawPath();
        return path.length() <= 256 ? path : path.substring(0, 256);
    }
}
