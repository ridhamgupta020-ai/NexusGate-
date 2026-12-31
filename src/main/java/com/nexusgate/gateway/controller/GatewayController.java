package com.nexusgate.gateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/gateway")
public class GatewayController {

    @GetMapping("/status")
    public Map<String, String> getStatus() {

        return Map.of(
                "service", "NexusGate",
                "status", "RUNNING",
                "version", "1.0",
                "message", "API Gateway is running successfully"
        );

    }
}