package com.openclaw.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway configuration properties
 */
@Configuration
@ConfigurationProperties(prefix = "openclaw.gateway")
public class GatewayConfig {

    /**
     * Whether to enable rate limiting
     */
    private boolean rateLimitEnabled = true;

    /**
     * Default rate limit requests per minute
     */
    private int defaultRateLimit = 60;

    /**
     * Whether to enable trace ID
     */
    private boolean traceEnabled = true;

    /**
     * Session timeout in seconds
     */
    private int sessionTimeout = 3600;

    /**
     * Maximum request body size in MB
     */
    private int maxRequestBodySize = 10;

    // Getters and Setters

    public boolean isRateLimitEnabled() {
        return rateLimitEnabled;
    }

    public void setRateLimitEnabled(boolean rateLimitEnabled) {
        this.rateLimitEnabled = rateLimitEnabled;
    }

    public int getDefaultRateLimit() {
        return defaultRateLimit;
    }

    public void setDefaultRateLimit(int defaultRateLimit) {
        this.defaultRateLimit = defaultRateLimit;
    }

    public boolean isTraceEnabled() {
        return traceEnabled;
    }

    public void setTraceEnabled(boolean traceEnabled) {
        this.traceEnabled = traceEnabled;
    }

    public int getSessionTimeout() {
        return sessionTimeout;
    }

    public void setSessionTimeout(int sessionTimeout) {
        this.sessionTimeout = sessionTimeout;
    }

    public int getMaxRequestBodySize() {
        return maxRequestBodySize;
    }

    public void setMaxRequestBodySize(int maxRequestBodySize) {
        this.maxRequestBodySize = maxRequestBodySize;
    }
}
