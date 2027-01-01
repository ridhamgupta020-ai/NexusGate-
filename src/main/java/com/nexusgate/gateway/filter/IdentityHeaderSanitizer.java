package com.nexusgate.gateway.filter;

import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class IdentityHeaderSanitizer implements WebFilter {
    private static final List<String> UNTRUSTED = List.of("X-Authenticated-User", "X-User-Id", "X-User-Roles", "X-API-Key-Id");
    @Override public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerWebExchange safe = exchange.mutate().request(request -> request.headers(headers -> UNTRUSTED.forEach(headers::remove))).build();
        return chain.filter(safe);
    }
}
