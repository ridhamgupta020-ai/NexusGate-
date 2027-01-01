package com.nexusgate.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.nexusgate.gateway.security.SecurityProperties;

@SpringBootApplication
@EnableConfigurationProperties(SecurityProperties.class)
public class NexusGateApplication {

    public static void main(String[] args) {

        SpringApplication.run(
                NexusGateApplication.class,
                args
        );

    }
}