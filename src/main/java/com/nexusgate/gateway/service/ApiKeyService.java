package com.nexusgate.gateway.service;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class ApiKeyService {
    private final WebClient client;
    private final String token;

    public ApiKeyService(WebClient.Builder builder,
                         @Value("${nexusgate.control-plane-url:http://localhost:8090}") String baseUrl,
                         @Value("${nexusgate.internal-token:}") String token) {
        this.client = builder.baseUrl(baseUrl).build();
        this.token = token;
    }

    public Mono<VerifiedApiKey> verify(String rawKey) {
        if (token.isBlank() || rawKey == null || rawKey.length() > 128) return Mono.empty();
        return client.post().uri("/internal/keys/verify")
                .headers(headers -> headers.setBearerAuth(token))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new VerificationRequest(rawKey))
                .retrieve().bodyToMono(VerificationResponse.class)
                .timeout(Duration.ofSeconds(2))
                .filter(response -> response.valid() && response.subject() != null)
                .map(response -> new VerifiedApiKey(response.subject(),response.keyId()))
                .onErrorResume(error -> Mono.empty());
    }

    private record VerificationRequest(String apiKey) {}
    private record VerificationResponse(boolean valid, String subject, Long keyId) {}
    public record VerifiedApiKey(String subject, Long keyId) {}
}
