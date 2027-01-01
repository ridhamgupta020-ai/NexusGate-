package com.nexusgate.gateway.routing;

import java.net.URI;
import java.time.Duration;
import java.util.*;
import org.slf4j.Logger;import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cloud.gateway.event.RefreshRoutesEvent;
import org.springframework.cloud.gateway.route.RouteDefinition;
import org.springframework.cloud.gateway.handler.predicate.PredicateDefinition;
import org.springframework.cloud.gateway.filter.FilterDefinition;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

@Service
public class DynamicRouteService implements ApplicationRunner {
    private static final Logger log=LoggerFactory.getLogger(DynamicRouteService.class);
    private final WebClient client;private final InMemoryRouteDefinitionRepository repository;private final ApplicationEventPublisher events;private final String token;private final Set<String> approvedHosts;
    public DynamicRouteService(WebClient.Builder builder,InMemoryRouteDefinitionRepository repository,ApplicationEventPublisher events,
      @Value("${nexusgate.control-plane-url:http://localhost:8090}")String baseUrl,@Value("${nexusgate.internal-token:}")String token,
      @Value("${nexusgate.routing.approved-hosts:product-service,user-service,order-service,localhost}")String hosts){this.client=builder.baseUrl(baseUrl).build();this.repository=repository;this.events=events;this.token=token;this.approvedHosts=Arrays.stream(hosts.split(",")).map(String::trim).filter(s->!s.isBlank()).collect(java.util.stream.Collectors.toUnmodifiableSet());}
    @Override public void run(org.springframework.boot.ApplicationArguments args){if(token.isBlank()){log.info("Dynamic route polling disabled because NEXUSGATE_INTERNAL_TOKEN is not configured");return;}Flux.interval(Duration.ZERO,Duration.ofSeconds(5)).concatMap(tick->refresh().onErrorResume(e->{log.warn("Dynamic route refresh failed; keeping last known good routes: {}",e.getClass().getSimpleName());return reactor.core.publisher.Mono.empty();})).subscribe();}
    public reactor.core.publisher.Mono<Void> refresh(){return client.get().uri("/internal/config/routes").headers(h->h.setBearerAuth(token)).retrieve().bodyToMono(new ParameterizedTypeReference<List<PublishedRoute>>(){}).map(this::validateAndConvert).doOnNext(routes->{repository.replaceAll(routes);events.publishEvent(new RefreshRoutesEvent(this));log.info("Published {} dynamic routes",routes.size());}).then();}
    private List<RouteDefinition> validateAndConvert(List<PublishedRoute> routes){List<RouteDefinition> result=new ArrayList<>();for(PublishedRoute route:routes){if(route.pathPattern()==null||!route.pathPattern().startsWith("/api/")||route.pathPattern().contains(".."))throw new IllegalArgumentException("Invalid route path");if(route.targets()==null||route.targets().isEmpty())throw new IllegalArgumentException("Route has no target");List<Map<String,Object>> targets=new ArrayList<>();for(var t:route.targets()){URI u=URI.create(t.uri());if(!"http".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null||(u.getRawPath()!=null&&!u.getRawPath().isEmpty()&&!"/".equals(u.getRawPath()))||u.getRawQuery()!=null||u.getFragment()!=null||!approvedHosts.contains(u.getHost()))throw new IllegalArgumentException("Route target is not approved");targets.add(Map.of("uri",t.uri(),"weight",Math.max(1,t.weight())));}RouteDefinition definition=new RouteDefinition();definition.setId("managed-"+route.id());definition.setUri(URI.create(targets.getFirst().get("uri").toString()));definition.setPredicates(List.of(new PredicateDefinition("Path="+route.pathPattern())));definition.setFilters(List.of(new FilterDefinition("StripPrefix=1"),new FilterDefinition("AddRequestHeader=X-NexusGate,gateway")));Map<String,Object> metadata=new HashMap<>();metadata.put("authorizationPolicy",route.authorizationPolicy());metadata.put("allowedMethods",route.methods());metadata.put("targets",targets);metadata.put("routeVersion",route.version());metadata.put("cacheTtlSeconds",route.cacheTtlSeconds());if(route.capacity()>0){metadata.put("rateLimitCapacity",route.capacity());metadata.put("rateLimitRefill",route.refillTokens());metadata.put("rateLimitPeriodMs",route.refillPeriodMs());}definition.setMetadata(metadata);result.add(definition);}return result;}
    public record PublishedRoute(String id,String pathPattern,List<String> methods,List<Target> targets,String authorizationPolicy,Long rateLimitPolicyId,int capacity,int refillTokens,long refillPeriodMs,int cacheTtlSeconds,long version){public record Target(String uri,int weight){}}
}
