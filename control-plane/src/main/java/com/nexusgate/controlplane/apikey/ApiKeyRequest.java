package com.nexusgate.controlplane.apikey;import jakarta.validation.constraints.*;import java.time.Instant;public record ApiKeyRequest(@NotBlank @Size(max=100)String name,Instant expiresAt){}
