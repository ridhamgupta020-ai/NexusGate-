package com.nexusgate.gateway.filter;

import com.nexusgate.gateway.cache.CacheService;
import com.nexusgate.gateway.cache.CacheService.CachedResponse;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.support.ServerWebExchangeUtils;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.*;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import org.reactivestreams.Publisher;

@Component
public class ResponseCacheFilter implements GlobalFilter,Ordered {
    private final CacheService cache;private final int maxBytes;
    public ResponseCacheFilter(CacheService cache,@Value("${nexusgate.cache.max-entry-bytes:262144}")int maxBytes){this.cache=cache;this.maxBytes=maxBytes;}
    @Override public int getOrder(){return -70;}
    @Override public Mono<Void> filter(ServerWebExchange exchange,GatewayFilterChain chain){
        Route route=exchange.getAttribute(ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR);if(route==null)return chain.filter(exchange);
        Object ttlValue=route.getMetadata().get("cacheTtlSeconds");int ttl=ttlValue instanceof Number n?n.intValue():0;
        if(ttl<=0||!HttpMethod.GET.equals(exchange.getRequest().getMethod())||exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION)!=null||exchange.getRequest().getHeaders().getFirst("X-API-Key")!=null||exchange.getRequest().getHeaders().getFirst(HttpHeaders.COOKIE)!=null||requestBypassesCache(exchange.getRequest().getHeaders()))return chain.filter(exchange);
        String key=key(route.getId(),exchange.getRequest().getURI(),exchange.getRequest().getHeaders());
        return cache.get(key).flatMap(hit->serve(exchange,hit).thenReturn(true))
                .defaultIfEmpty(false).flatMap(hit->hit?Mono.empty():capture(exchange,chain,key,ttl));
    }
    private Mono<Void> serve(ServerWebExchange exchange,CachedResponse hit){
        exchange.getResponse().setStatusCode(HttpStatusCode.valueOf(hit.status()));hit.headers().forEach((name,values)->{if(!hopByHop(name))exchange.getResponse().getHeaders().put(name,new ArrayList<>(values));});
        DataBuffer body=exchange.getResponse().bufferFactory().wrap(hit.body());return exchange.getResponse().writeWith(Mono.just(body));
    }
    private Mono<Void> capture(ServerWebExchange exchange,GatewayFilterChain chain,String key,int ttl){
        var delegate=exchange.getResponse();ByteArrayOutputStream bytes=new ByteArrayOutputStream();boolean[] oversize={false};
        ServerHttpResponseDecorator decorated=new ServerHttpResponseDecorator(delegate){
            @Override public Mono<Void> writeWith(Publisher<? extends DataBuffer> body){
                Flux<DataBuffer> forwarding=Flux.from(body).map(buffer->{byte[] part=new byte[buffer.readableByteCount()];buffer.read(part);DataBufferUtils.release(buffer);if(!oversize[0]&&bytes.size()+part.length<=maxBytes)bytes.writeBytes(part);else oversize[0]=true;return bufferFactory().wrap(part);});
                return super.writeWith(forwarding.doOnComplete(()->storeIfEligible(exchange,key,ttl,bytes,oversize[0],getStatusCode(),getHeaders())));
            }
            @Override public Mono<Void> writeAndFlushWith(Publisher<? extends Publisher<? extends DataBuffer>> body){return writeWith(Flux.from(body).flatMapSequential(Flux::from));}
        };
        return chain.filter(exchange.mutate().response(decorated).build());
    }
    private void storeIfEligible(ServerWebExchange exchange,String key,int ttl,ByteArrayOutputStream bytes,boolean oversize,HttpStatusCode status,HttpHeaders headers){
        if(oversize||status==null||status.value()!=200||hasNoStore(headers)||headers.getFirst(HttpHeaders.SET_COOKIE)!=null||"*".equals(headers.getFirst(HttpHeaders.VARY))||!varySupported(headers.getFirst(HttpHeaders.VARY)))return;
        Map<String,List<String>> safe=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);headers.forEach((name,values)->{if(!hopByHop(name))safe.put(name,List.copyOf(values));});
        cache.put(key,status.value(),safe,bytes.toByteArray(),Duration.ofSeconds(ttl)).onErrorResume(e->Mono.empty()).subscribe();
    }
    private boolean hasNoStore(HttpHeaders h){String value=h.getCacheControl();return value!=null&&(value.contains("no-store")||value.contains("private")||value.contains("no-cache"));}
    private boolean requestBypassesCache(HttpHeaders headers){String value=headers.getCacheControl();return value!=null&&(hasNoStore(headers)||value.contains("max-age=0")||value.contains("max-age= 0"));}
    private boolean varySupported(String value){if(value==null||value.isBlank())return true;return Arrays.stream(value.split(",")).map(String::trim).allMatch(name->Set.of("accept","accept-language","accept-encoding").contains(name.toLowerCase(Locale.ROOT)));}
    private boolean hopByHop(String name){return Set.of("connection","keep-alive","proxy-authenticate","proxy-authorization","te","trailer","transfer-encoding","upgrade","content-length").contains(name.toLowerCase(Locale.ROOT));}
    private String key(String route,URI uri,HttpHeaders headers){String source=String.join("|",route,Objects.toString(uri.getRawPath(),""),Objects.toString(uri.getRawQuery(),""),Objects.toString(headers.getFirst(HttpHeaders.ACCEPT),""),Objects.toString(headers.getFirst(HttpHeaders.ACCEPT_LANGUAGE),""),Objects.toString(headers.getFirst(HttpHeaders.ACCEPT_ENCODING),""));try{return "nexusgate:cache:"+java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(source.getBytes(java.nio.charset.StandardCharsets.UTF_8)));}catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
