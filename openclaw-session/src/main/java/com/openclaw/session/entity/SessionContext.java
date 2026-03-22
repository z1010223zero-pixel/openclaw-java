package com.openclaw.session.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Session Context - holds runtime session state
 * Stored in Redis for fast access
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionContext implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Session ID
     */
    private String sessionId;

    /**
     * User ID
     */
    private String userId;

    /**
     * Channel ID
     */
    private String channelId;

    /**
     * Account ID
     */
    private String accountId;

    /**
     * Agent ID
     */
    private String agentId;

    /**
     * Current conversation history (for context window)
     */
    @Builder.Default
    private Map<String, Object> conversationHistory = new HashMap<>();

    /**
     * Session variables
     */
    @Builder.Default
    private Map<String, Object> variables = new HashMap<>();

    /**
     * User preferences for this session
     */
    @Builder.Default
    private Map<String, Object> preferences = new HashMap<>();

    /**
     * Tool execution results
     */
    @Builder.Default
    private Map<String, Object> toolResults = new HashMap<>();

    /**
     * Last message timestamp
     */
    private LocalDateTime lastMessageAt;

    /**
     * Message count in this session
     */
    @Builder.Default
    private int messageCount = 0;

    /**
     * Token usage estimate
     */
    @Builder.Default
    private long tokenUsage = 0;

    /**
     * Current turn count
     */
    @Builder.Default
    private int turnCount = 0;

    /**
     * Whether session is waiting for agent response
     */
    @Builder.Default
    private boolean waitingForResponse = false;

    /**
     * Current task ID if processing
     */
    private String currentTaskId;

    /**
     * Session start time
     */
    private LocalDateTime startedAt;

    /**
     * TTL in seconds (for Redis)
     */
    @Builder.Default
    private long ttlSeconds = 3600;

    /**
     * Add a variable to session context
     */
    public void setVariable(String key, Object value) {
        if (variables == null) {
            variables = new HashMap<>();
        }
        variables.put(key, value);
    }

    /**
     * Get a variable from session context
     */
    @SuppressWarnings("unchecked")
    public <T> T getVariable(String key) {
        return variables != null ? (T) variables.get(key) : null;
    }

    /**
     * Remove a variable
     */
    public void removeVariable(String key) {
        if (variables != null) {
            variables.remove(key);
        }
    }

    /**
     * Increment message count
     */
    public void incrementMessageCount() {
        messageCount++;
        lastMessageAt = LocalDateTime.now();
    }

    /**
     * Increment turn count
     */
    public void incrementTurnCount() {
        turnCount++;
    }

    /**
     * Add token usage
     */
    public void addTokenUsage(long tokens) {
        tokenUsage += tokens;
    }

    /**
     * Check if session has expired
     */
    public boolean isExpired() {
        return lastMessageAt != null && 
               lastMessageAt.plusSeconds(ttlSeconds).isBefore(LocalDateTime.now());
    }
}
