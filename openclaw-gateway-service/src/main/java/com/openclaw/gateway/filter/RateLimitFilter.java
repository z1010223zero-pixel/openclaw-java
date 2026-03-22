package com.openclaw.gateway.filter;

import com.openclaw.gateway.config.GatewayConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Rate limiting filter using Redis for distributed rate limiting
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitFilter implements GlobalFilter, Ordered {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final GatewayConfig gatewayConfig;

    private static final String RATE_LIMIT_KEY_PREFIX = "openclaw:rate:";
    private static final String RATE_LIMIT_REMAINING_HEADER = "X-RateLimit-Remaining";
    private static final String RATE_LIMIT_LIMIT_HEADER = "X-RateLimit-Limit";
    private static final String RATE_LIMIT_RESET_HEADER = "X-RateLimit-Reset";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Skip if rate limiting is disabled
        if (!gatewayConfig.isRateLimitEnabled()) {
            return chain.filter(exchange);
        }

        ServerHttpRequest request = exchange.getRequest();
        String clientId = resolveClientId(exchange);
        String path = request.getURI().getPath();

        // Build rate limit key
        String key = buildRateLimitKey(clientId, path);

        // Get rate limit for this client/path
        int rateLimit = resolveRateLimit(exchange);

        return checkRateLimit(key, rateLimit)
                .flatMap(allowed -> {
                    if (allowed) {
                        return incrementCounter(key, rateLimit)
                                .flatMap(remaining -> {
                                    // Add rate limit headers to response
                                    exchange.getResponse().getHeaders().add(RATE_LIMIT_LIMIT_HEADER, String.valueOf(rateLimit));
                                    exchange.getResponse().getHeaders().add(RATE_LIMIT_REMAINING_HEADER, String.valueOf(remaining));
                                    exchange.getResponse().getHeaders().add(RATE_LIMIT_RESET_HEADER, String.valueOf(System.currentTimeMillis() / 1000 + 60));
                                    return chain.filter(exchange);
                                });
                    } else {
                        log.warn("Rate limit exceeded for client: {} path: {}", clientId, path);
                        return rateLimitExceeded(exchange);
                    }
                })
                .onErrorResume(e -> {
                    log.error("Rate limit check failed: {}", e.getMessage());
                    // Allow request on error (fail open)
                    return chain.filter(exchange);
                });
    }

    /**
     * Resolve client identifier for rate limiting
     */
    private String resolveClientId(ServerWebExchange exchange) {
        // Try to get user ID from auth context first
        Object userContext = exchange.getAttributes().get("userContext");
        if (userContext != null) {
            // Extract userId from AuthUserContext
            try {
                return (String) userContext.getClass().getMethod("getUserId").invoke(userContext);
            } catch (Exception e) {
                // Fall through to IP-based limiting
            }
        }

        // Fall back to IP-based limiting
        ServerHttpRequest request = exchange.getRequest();
        if (request.getRemoteAddress() != null) {
            return request.getRemoteAddress().getAddress().getHostAddress();
        }

        return "anonymous";
    }

    /**
     * Resolve rate limit for this request
     */
    private int resolveRateLimit(ServerWebExchange exchange) {
        // Check for custom rate limit in exchange attributes
        Object customLimit = exchange.getAttributes().get("rateLimit");
        if (customLimit instanceof Integer) {
            return (Integer) customLimit;
        }

        // Use default rate limit
        return gatewayConfig.getDefaultRateLimit();
    }

    /**
     * Build rate limit key for Redis
     */
    private String buildRateLimitKey(String clientId, String path) {
        // Use minute-level granularity for time window
        long minute = System.currentTimeMillis() / 60000;
        return String.format("%s%s:%s:%d", RATE_LIMIT_KEY_PREFIX, clientId, path.hashCode(), minute);
    }

    /**
     * Check if request is allowed under rate limit
     */
    private Mono<Boolean> checkRateLimit(String key, int limit) {
        return redisTemplate.opsForValue()
                .get(key)
                .map(count -> Integer.parseInt(count) < limit)
                .defaultIfEmpty(true);
    }

    /**
     * Increment counter and return remaining count
     */
    private Mono<Integer> incrementCounter(String key, int limit) {
        return redisTemplate.opsForValue()
                .increment(key)
                .flatMap(count -> {
                    // Set expiry on first increment
                    if (count == 1) {
                        return redisTemplate.expire(key, Duration.ofMinutes(1))
                                .thenReturn((int) (limit - count));
                    }
                    return Mono.just((int) (limit - count));
                });
    }

    /**
     * Return rate limit exceeded response
     */
    private Mono<Void> rateLimitExceeded(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        exchange.getResponse().getHeaders().add("Retry-After", "60");
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        // Execute after AuthGlobalFilter
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }
}