package com.openclaw.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

/**
 * Filter to log request and response information
 */
@Slf4j
@Component
public class RequestLogFilter implements GlobalFilter, Ordered {

    private static final String START_TIME_ATTRIBUTE = "startTime";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Record start time
        exchange.getAttributes().put(START_TIME_ATTRIBUTE, Instant.now());
        
        String traceId = exchange.getAttributeOrDefault("traceId", "none");
        
        log.info("[{}] {} {} from {}",
                traceId,
                request.getMethod(),
                request.getURI(),
                request.getRemoteAddress());
        
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            Instant startTime = exchange.getAttribute(START_TIME_ATTRIBUTE);
            if (startTime != null) {
                long duration = java.time.Duration.between(startTime, Instant.now()).toMillis();
                ServerHttpResponse response = exchange.getResponse();
                
                log.info("[{}] {} {} - {} ({}ms)",
                        traceId,
                        request.getMethod(),
                        request.getURI(),
                        response.getStatusCode(),
                        duration);
            }
        }));
    }

    @Override
    public int getOrder() {
        // Execute after TraceIdFilter
        return Ordered.HIGHEST_PRECEDENCE + 1;
    }
}
