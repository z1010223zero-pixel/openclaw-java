package com.openclaw.gateway.config.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT authentication configuration properties
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "openclaw.jwt")
public class JwtAuthConfig {

    /**
     * JWT secret key for signing tokens
     */
    private String secret = "openclaw-default-secret-key-change-in-production";

    /**
     * JWT issuer
     */
    private String issuer = "openclaw";

    /**
     * Token expiration time in seconds (default: 24 hours)
     */
    private long expiration = 86400;

    /**
     * Refresh token expiration time in seconds (default: 7 days)
     */
    private long refreshExpiration = 604800;

    /**
     * Token header name
     */
    private String header = "Authorization";

    /**
     * Token prefix
     */
    private String prefix = "Bearer ";

    /**
     * Whether JWT authentication is enabled
     */
    private boolean enabled = true;

    /**
     * Clock skew tolerance in seconds for token validation
     */
    private long clockSkew = 60;
}