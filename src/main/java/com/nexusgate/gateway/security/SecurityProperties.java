package com.nexusgate.gateway.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nexusgate.security.jwt")
public record SecurityProperties(String issuer, String jwkSetUri, String audience) {
}
