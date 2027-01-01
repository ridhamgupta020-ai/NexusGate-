package com.nexusgate.gateway.routing;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

@Component
public class WeightedUpstreamFilter implements GlobalFilter, Ordered {
    private final Map<String, AtomicLong> sequence = new ConcurrentHashMap<>();

    @Override
    public int getOrder() {
        return 10001;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Route route = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        if (route == null) {
            return chain.filter(exchange);
        }
        Object raw = route.getMetadata().get("targets");
        if (!(raw instanceof List<?> list) || list.isEmpty()) {
            return chain.filter(exchange);
        }

        List<Target> targets = new ArrayList<>();
        int total = 0;
        for (Object item : list) {
            if (item instanceof Map<?, ?> map) {
                try {
                    Target target = new Target(URI.create(map.get("uri").toString()),
                            Math.max(1, Integer.parseInt(map.get("weight").toString())));
                    targets.add(target);
                    total += target.weight();
                } catch (RuntimeException ignored) {
                    // Invalid dynamic metadata is ignored; route publication validates targets.
                }
            }
        }
        if (targets.isEmpty()) {
            return chain.filter(exchange);
        }

        long selected = Math.floorMod(sequence.computeIfAbsent(route.getId(), key -> new AtomicLong()).getAndIncrement(), total);
        for (Target target : targets) {
            if (selected < target.weight()) {
                URI current = exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR);
                URI selectedUri = UriComponentsBuilder.fromUri(target.uri())
                        .replacePath(current == null ? "/" : current.getRawPath())
                        .replaceQuery(current == null ? null : current.getRawQuery())
                        .build(true).toUri();
                exchange.getAttributes().put(ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR, selectedUri);
                break;
            }
            selected -= target.weight();
        }
        return chain.filter(exchange);
    }

    private record Target(URI uri, int weight) {}
}
