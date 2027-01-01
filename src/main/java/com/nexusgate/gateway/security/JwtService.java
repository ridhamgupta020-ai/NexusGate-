package com.nexusgate.gateway.security;

import java.util.List;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class JwtService {
    private final SecurityProperties properties;
    private final ReactiveJwtDecoder decoder;

    public JwtService(SecurityProperties properties) {
        this.properties = properties;
        this.decoder = properties.issuer() == null || properties.issuer().isBlank()
                ? null : ReactiveJwtDecoders.fromIssuerLocation(properties.issuer());
    }

    public Mono<Jwt> decode(String token) {
        if (decoder == null) return Mono.error(new IllegalStateException("JWT issuer is not configured"));
        return decoder.decode(token).flatMap(jwt -> {
            List<String> audiences = jwt.getAudience();
            return audiences.contains(properties.audience()) ? Mono.just(jwt)
                    : Mono.error(new IllegalArgumentException("JWT audience is invalid"));
        });
    }
}
