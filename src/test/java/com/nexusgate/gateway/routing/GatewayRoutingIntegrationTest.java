package com.nexusgate.gateway.routing;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "nexusgate.rate-limit.enabled=false")
class GatewayRoutingIntegrationTest {
    private static HttpServer upstream;
    @LocalServerPort private int port;
    private WebTestClient client(){return WebTestClient.bindToServer().baseUrl("http://127.0.0.1:"+port).build();}

    @BeforeAll static void startUpstream() throws IOException {
        upstream=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        upstream.createContext("/products/42",exchange->{
            byte[] body="{\"id\":42,\"forwarded\":true}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type","application/json");
            exchange.sendResponseHeaders(200,body.length);exchange.getResponseBody().write(body);exchange.close();
        });
        upstream.start();
    }
    @AfterAll static void stopUpstream(){if(upstream!=null)upstream.stop(0);}
    @DynamicPropertySource static void upstreamProperties(DynamicPropertyRegistry properties){
        properties.add("nexusgate.upstreams.product",()->"http://127.0.0.1:"+upstream.getAddress().getPort());
        properties.add("nexusgate.upstreams.user",()->"http://127.0.0.1:1");
    }
    @Test void forwardsProductRequestAndStripsGatewayPrefix(){
        client().get().uri("/api/products/42").exchange().expectStatus().isOk()
                .expectHeader().exists("X-Correlation-ID")
                .expectBody().jsonPath("$.id").isEqualTo(42).jsonPath("$.forwarded").isEqualTo(true);
    }
    @Test void exposesReadinessEndpoint(){
        client().get().uri("/gateway/ready").exchange().expectStatus().isOk().expectBody().jsonPath("$.status").isEqualTo("READY");
    }
    @Test void upstreamConnectionFailureReturnsGatewayServiceUnavailable(){
        client().get().uri("/api/users/1").header("X-Correlation-ID", "upstream-failure-test")
                .exchange().expectStatus().isEqualTo(503)
                .expectHeader().contentType("application/json")
                .expectHeader().valueEquals("X-Correlation-ID", "upstream-failure-test")
                .expectBody().jsonPath("$.status").isEqualTo(503)
                .jsonPath("$.code").isEqualTo("UPSTREAM_UNAVAILABLE");
    }
}
