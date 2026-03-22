package com.openclaw.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Standard result codes
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    // Success (2xx)
    SUCCESS(200, "Operation successful"),
    CREATED(201, "Resource created"),
    ACCEPTED(202, "Request accepted"),
    NO_CONTENT(204, "No content"),

    // Client errors (4xx)
    BAD_REQUEST(400, "Invalid request"),
    UNAUTHORIZED(401, "Authentication required"),
    FORBIDDEN(403, "Access denied"),
    NOT_FOUND(404, "Resource not found"),
    CONFLICT(409, "Resource conflict"),
    UNPROCESSABLE_ENTITY(422, "Validation failed"),
    TOO_MANY_REQUESTS(429, "Rate limit exceeded"),

    // Server errors (5xx)
    INTERNAL_ERROR(500, "Internal server error"),
    SERVICE_UNAVAILABLE(503, "Service unavailable"),
    GATEWAY_TIMEOUT(504, "Gateway timeout"),

    // Business codes (1xxx)
    AGENT_NOT_FOUND(1001, "Agent not found"),
    AGENT_DISABLED(1002, "Agent is disabled"),
    SESSION_NOT_FOUND(1003, "Session not found"),
    SESSION_EXPIRED(1004, "Session expired"),
    TOOL_NOT_FOUND(2001, "Tool not found"),
    TOOL_FORBIDDEN(2002, "Tool execution forbidden"),
    SKILL_NOT_FOUND(3001, "Skill not found"),
    MEMORY_NOT_FOUND(4001, "Memory not found"),
    CHANNEL_NOT_FOUND(5001, "Channel not found"),
    CHANNEL_DISABLED(5002, "Channel is disabled");

    private final int code;
    private final String message;
    
    /**
     * Get code as String (Lombok @Getter generates getCode() returning int)
     * This method provides String representation for API responses
     */
    public String getCodeString() {
        return String.valueOf(code);
    }
}
