package com.openclaw.gateway.filter;

import com.openclaw.gateway.config.security.AuthUserContext;
import com.openclaw.gateway.config.security.JwtAuthConfig;
import com.openclaw.gateway.config.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Global authentication filter for JWT token validation
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtAuthConfig jwtAuthConfig;

    /**
     * Paths that don't require authentication
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/actuator/health",
            "/actuator/info",
            "/auth/login",
            "/auth/register",
            "/auth/refresh",
            "/auth/callback",
            "/ws/",
            "/swagger-ui/",
            "/v3/api-docs/",
            "/webjars/"
    );

    /**
     * Header name for user context
     */
    private static final String USER_CONTEXT_HEADER = "X-User-Context";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Skip authentication if disabled
        if (!jwtAuthConfig.isEnabled()) {
            return chain.filter(exchange);
        }

        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Check if path is in white list
        if (isWhiteListed(path)) {
            return chain.filter(exchange);
        }

        // Extract token from header
        String authHeader = request.getHeaders().getFirst(jwtAuthConfig.getHeader());
        if (authHeader == null || !authHeader.startsWith(jwtAuthConfig.getPrefix())) {
            log.debug("Missing or invalid Authorization header for path: {}", path);
            return unauthorized(exchange, "Missing or invalid Authorization header");
        }

        String token = authHeader.substring(jwtAuthConfig.getPrefix().length());

        try {
            // Validate token and extract claims
            Claims claims = jwtTokenProvider.validateToken(token);

            // Build user context
            AuthUserContext userContext = buildUserContext(claims, request);

            // Add user context to request headers for downstream services
            ServerHttpRequest mutatedRequest = request.mutate()
                    .header(USER_CONTEXT_HEADER, userContext.getUserId())
                    .header("X-User-Id", userContext.getUserId())
                    .header("X-User-Name", userContext.getUsername())
                    .build();

            // Store user context in exchange attributes
            exchange.getAttributes().put("userContext", userContext);

            log.debug("Authenticated user: {} for path: {}", userContext.getUserId(), path);

            return chain.filter(exchange.mutate().request(mutatedRequest).build());

        } catch (Exception e) {
            log.warn("Authentication failed for path {}: {}", path, e.getMessage());
            return unauthorized(exchange, e.getMessage());
        }
    }

    /**
     * Check if path is in white list
     */
    private boolean isWhiteListed(String path) {
        return WHITE_LIST.stream().anyMatch(path::startsWith);
    }

    /**
     * Build user context from JWT claims
     */
    @SuppressWarnings("unchecked")
    private AuthUserContext buildUserContext(Claims claims, ServerHttpRequest request) {
        Set<String> roles = new HashSet<>();
        Object rolesObj = claims.get("roles");
        if (rolesObj instanceof List) {
            ((List<String>) rolesObj).forEach(roles::add);
        }

        Set<String> permissions = new HashSet<>();
        Object permissionsObj = claims.get("permissions");
        if (permissionsObj instanceof List) {
            ((List<String>) permissionsObj).forEach(permissions::add);
        }

        return AuthUserContext.builder()
                .userId(claims.getSubject())
                .username(claims.get("username", String.class))
                .roles(roles)
                .permissions(permissions)
                .tokenId(claims.getId())
                .admin(roles.contains("ADMIN") || roles.contains("admin"))
                .clientIp(request.getRemoteAddress() != null 
                        ? request.getRemoteAddress().getAddress().getHostAddress() 
                        : null)
                .build();
    }

    /**
     * Return unauthorized response
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add("X-Auth-Error", message);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        // Execute after TraceIdFilter but before RateLimitFilter
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}