package com.nexusgate.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestController
@RequestMapping("/gateway")
public class GatewayController {

    private final ApplicationAvailability availability;

    public GatewayController(ApplicationAvailability availability) {
        this.availability = availability;
    }

    @GetMapping("/status")
    public Map<String, String> getStatus() {

        return Map.of(
                "service", "NexusGate",
                "status", "RUNNING",
                "version", "1.0.0"
        );

    }

    @GetMapping("/ready")
    public ResponseEntity<Map<String, String>> readiness() {
        boolean accepting = availability.getReadinessState() == ReadinessState.ACCEPTING_TRAFFIC;
        return ResponseEntity.status(accepting ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("service", "NexusGate", "status", accepting ? "READY" : "NOT_READY"));
    }
}
