package com.nexusgate.controlplane.apikey;import jakarta.validation.constraints.NotBlank;public record ApiKeyVerificationRequest(@NotBlank String apiKey){}
