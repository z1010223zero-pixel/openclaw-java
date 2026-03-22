package com.openclaw.session.service;

import com.openclaw.common.model.Result;
import com.openclaw.session.entity.Session;
import com.openclaw.session.entity.SessionContext;
import com.openclaw.session.entity.SessionEvent;

import java.util.List;

/**
 * Session Service Interface
 */
public interface SessionService {

    // ==================== Session Lifecycle ====================

    /**
     * Create a new session
     */
    Result<Session> createSession(String userId, String channelId, String accountId, String agentId);

    /**
     * Get session by ID
     */
    Result<Session> getSession(String sessionId);

    /**
     * Get or create session
     */
    Result<Session> getOrCreateSession(String userId, String channelId, String accountId, String agentId);

    /**
     * End session
     */
    Result<Void> endSession(String sessionId);

    /**
     * Delete session
     */
    Result<Void> deleteSession(String sessionId);

    // ==================== Session State ====================

    /**
     * Get session context from Redis
     */
    SessionContext getSessionContext(String sessionId);

    /**
     * Save session context to Redis
     */
    void saveSessionContext(SessionContext context);

    /**
     * Update session status
     */
    Result<Void> updateSessionStatus(String sessionId, String status);

    /**
     * Touch session (update last activity)
     */
    Result<Void> touchSession(String sessionId);

    // ==================== Session Query ====================

    /**
     * List user's sessions
     */
    Result<List<Session>> listUserSessions(String userId);

    /**
     * List active sessions
     */
    Result<List<Session>> listActiveSessions();

    /**
     * Get recent sessions for user
     */
    Result<List<Session>> getRecentSessions(String userId, int limit);

    // ==================== Session Events ====================

    /**
     * Record session event
     */
    Result<Void> recordEvent(String sessionId, String eventType, String eventData);

    /**
     * Get session events
     */
    Result<List<SessionEvent>> getSessionEvents(String sessionId);

    /**
     * Get session timeline (events + messages)
     */
    Result<List<Object>> getSessionTimeline(String sessionId);

    // ==================== Session Maintenance ====================

    /**
     * Cleanup expired sessions
     */
    Result<Integer> cleanupExpiredSessions();

    /**
     * Get session statistics
     */
    Result<SessionStats> getSessionStats(String userId);

    // ==================== Stats DTO ====================

    record SessionStats(
            long totalSessions,
            long activeSessions,
            long totalMessages,
            long totalTokenUsage,
            double avgSessionDuration
    ) {}
}
