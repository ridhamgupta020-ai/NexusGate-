package com.nexusgate.gateway.routing;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.route.RouteDefinitionRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
public class InMemoryRouteDefinitionRepository implements RouteDefinitionRepository {
    private final Map<String,RouteDefinition> definitions=new ConcurrentHashMap<>();
    @Override public Flux<RouteDefinition> getRouteDefinitions(){return Flux.fromIterable(definitions.values());}
    @Override public Mono<Void> save(Mono<RouteDefinition> definition){return definition.doOnNext(d->definitions.put(d.getId(),d)).then();}
    @Override public Mono<Void> delete(Mono<String> id){return id.doOnNext(definitions::remove).then();}
    public void replaceAll(Iterable<RouteDefinition> next){definitions.clear();for(RouteDefinition d:next)definitions.put(d.getId(),d);}
}
