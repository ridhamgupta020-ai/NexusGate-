package com.nexusgate.gateway.security;

import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class JwtService {
    private final SecurityProperties properties;
    private final ReactiveJwtDecoder decoder;
    public JwtService(SecurityProperties properties) {
        this.properties=properties;
        if(properties.issuer()==null||properties.issuer().isBlank()){decoder=null;return;}
        NimbusReactiveJwtDecoder nimbus=properties.jwkSetUri()==null||properties.jwkSetUri().isBlank()
                ?NimbusReactiveJwtDecoder.withIssuerLocation(properties.issuer()).build()
                :NimbusReactiveJwtDecoder.withJwkSetUri(properties.jwkSetUri()).build();
        OAuth2TokenValidator<Jwt> issuer=JwtValidators.createDefaultWithIssuer(properties.issuer());
        OAuth2TokenValidator<Jwt> audience=jwt->jwt.getAudience().contains(properties.audience())?OAuth2TokenValidatorResult.success():OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","Required audience is missing",null));
        nimbus.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuer,audience));decoder=nimbus;
    }
    public Mono<Jwt> decode(String token){if(decoder==null)return Mono.error(new IllegalStateException("JWT issuer is not configured"));return decoder.decode(token);}
}
