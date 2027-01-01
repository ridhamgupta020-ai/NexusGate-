package com.nexusgate.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexusgate.gateway.model.ErrorResponse;
import com.nexusgate.gateway.security.JwtService;
import com.nexusgate.gateway.service.ApiKeyService;
import java.time.Instant;
import java.util.*;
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
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {
    public static final String ROUTE_ATTRIBUTE = "nexusgate.route";
    private final JwtService jwtService;
    private final ApiKeyService apiKeys;
    private final ObjectMapper mapper;
    public JwtAuthenticationFilter(JwtService jwtService, ApiKeyService apiKeys, ObjectMapper mapper) {
        this.jwtService=jwtService; this.apiKeys=apiKeys; this.mapper=mapper;
    }
    @Override public int getOrder(){return -100;}
    @Override public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        Route route=exchange.getAttribute(org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);
        if(route==null)return chain.filter(exchange);
        Object methods=route.getMetadata().get("allowedMethods");
        if(methods instanceof Collection<?> allowed && !allowed.contains(exchange.getRequest().getMethod().name()))
            return fail(exchange,HttpStatus.METHOD_NOT_ALLOWED,"METHOD_NOT_ALLOWED","This method is not enabled for the route");
        String policy=String.valueOf(route.getMetadata().getOrDefault("authorizationPolicy","PUBLIC"));
        if("PUBLIC".equalsIgnoreCase(policy))return chain.filter(exchange);
        if("API_KEY".equalsIgnoreCase(policy)){
            String key=exchange.getRequest().getHeaders().getFirst("X-API-Key");
            return apiKeys.verify(key).flatMap(identity->chain.filter(withIdentity(exchange,identity.subject(),List.of("DEVELOPER"))))
                    .switchIfEmpty(unauthorized(exchange,"API_KEY_REQUIRED","A valid API key is required"));
        }
        String authorization=exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if(authorization==null||!authorization.startsWith("Bearer "))return unauthorized(exchange,"JWT_REQUIRED","A bearer token is required");
        String token=authorization.substring(7);
        return jwtService.decode(token)
                .flatMap(jwt->{
                    String subject=jwt.getSubject();
                    if(subject==null||subject.isBlank())return unauthorized(exchange,"JWT_INVALID","The token subject is missing");
                    Set<String> roles=roles(jwt.getClaims());
                    if("ADMIN".equalsIgnoreCase(policy)&&!roles.contains("ADMIN"))return forbidden(exchange);
                    return chain.filter(withIdentity(exchange,subject,new ArrayList<>(roles)));
                })
                .onErrorResume(error->unauthorized(exchange,"JWT_INVALID","The bearer token is invalid or expired"));
    }
    private Set<String> roles(Map<String,Object> claims){
        Set<String> result=new HashSet<>();Object direct=claims.get("roles");if(direct instanceof Collection<?> values)values.forEach(v->result.add(String.valueOf(v).replace("ROLE_","")));
        Object realm=claims.get("realm_access");if(realm instanceof Map<?,?> map&&map.get("roles") instanceof Collection<?> values)values.forEach(v->result.add(String.valueOf(v).toUpperCase(Locale.ROOT)));
        return result;
    }
    private ServerWebExchange withIdentity(ServerWebExchange exchange,String subject,List<String> roles){
        return exchange.mutate().request(request->request.headers(headers->{headers.set("X-Authenticated-User",subject);headers.set("X-User-Roles",String.join(",",roles));})).build();
    }
    private Mono<Void> unauthorized(ServerWebExchange e,String code,String message){return fail(e,HttpStatus.UNAUTHORIZED,code,message);}
    private Mono<Void> forbidden(ServerWebExchange e){return fail(e,HttpStatus.FORBIDDEN,"FORBIDDEN","The caller does not have permission for this route");}
    private Mono<Void> fail(ServerWebExchange e,HttpStatus status,String code,String message){
        ErrorResponse body=new ErrorResponse(Instant.now(),status.value(),code,message,e.getResponse().getHeaders().getFirst(CorrelationIdFilter.HEADER));
        try{byte[] bytes=mapper.writeValueAsBytes(body);e.getResponse().setStatusCode(status);e.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);DataBuffer buffer=e.getResponse().bufferFactory().wrap(bytes);return e.getResponse().writeWith(Mono.just(buffer));}catch(Exception error){return Mono.error(error);}
    }
}
