package com.nexusgate.gateway.model;

import java.time.Instant;

public record ErrorResponse(Instant timestamp, int status, String code, String message, String correlationId) {
}
