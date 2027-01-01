package com.nexusgate.gateway.exception;

import tools.jackson.databind.ObjectMapper;
import com.nexusgate.gateway.filter.CorrelationIdFilter;
import com.nexusgate.gateway.model.ErrorResponse;
import java.time.Instant;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.concurrent.TimeoutException;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.support.NotFoundException;
import reactor.core.publisher.Mono;

@Component
@Order(-2)
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {
    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable error) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(error);
        }
        HttpStatus status = error instanceof NotFoundException
                ? HttpStatus.NOT_FOUND : isUnavailable(error) ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.BAD_GATEWAY;
        String message = status == HttpStatus.NOT_FOUND ? "No route is configured for this request"
                : status == HttpStatus.SERVICE_UNAVAILABLE ? "The upstream service is temporarily unavailable"
                : "The upstream service could not complete the request";
        String correlationId = exchange.getResponse().getHeaders().getFirst(CorrelationIdFilter.HEADER);
        ErrorResponse body = new ErrorResponse(Instant.now(), status.value(),
                status == HttpStatus.NOT_FOUND ? "ROUTE_NOT_FOUND"
                        : status == HttpStatus.SERVICE_UNAVAILABLE ? "UPSTREAM_UNAVAILABLE" : "UPSTREAM_FAILURE",
                message, correlationId);
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(body);
            exchange.getResponse().setStatusCode(status);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception serializationFailure) {
            return Mono.error(serializationFailure);
        }
    }

    private boolean isUnavailable(Throwable error) {
        Throwable cause = error;
        while (cause != null) {
            if (cause instanceof ConnectException || cause instanceof SocketTimeoutException
                    || cause instanceof TimeoutException
                    || cause.getClass().getSimpleName().equals("ConnectTimeoutException")
                    || cause.getClass().getSimpleName().equals("TimeoutException")) {
                return true;
            }
            if (cause.getCause() == cause) {
                break;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
