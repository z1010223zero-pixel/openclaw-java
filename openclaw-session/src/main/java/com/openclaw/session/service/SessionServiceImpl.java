package com.openclaw.session.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openclaw.common.enums.ResultCode;
import com.openclaw.common.enums.SessionStatus;
import com.openclaw.common.model.Result;
import com.openclaw.session.entity.Session;
import com.openclaw.session.entity.SessionContext;
import com.openclaw.session.entity.SessionEvent;
import com.openclaw.session.mapper.SessionEventMapper;
import com.openclaw.session.mapper.SessionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Session Service Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private final SessionMapper sessionMapper;
    private final SessionEventMapper eventMapper;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    private static final String SESSION_CONTEXT_KEY_PREFIX = "openclaw:session:context:";
    private static final String SESSION_LOCK_KEY_PREFIX = "openclaw:session:lock:";
    private static final long DEFAULT_SESSION_TTL = 3600; // 1 hour

    // ==================== Session Lifecycle ====================

    @Override
    @Transactional
    public Result<Session> createSession(String userId, String channelId, String accountId, String agentId) {
        // Check for existing active session
        Optional<Session> existing = sessionMapper.findActiveSession(userId, channelId);
        if (existing.isPresent()) {
            log.info("Returning existing active session: {}", existing.get().getId());
            return Result.success(existing.get());
        }

        Session session = new Session();
        session.setUserId(userId);
        session.setChannelId(channelId);
        session.setAccountId(accountId);
        session.setAgentId(agentId);
        session.setStatus(SessionStatus.ACTIVE);
        session.setMessageCount(0);
        session.setTokenUsage(0L);
        session.setErrorCount(0);
        session.setPinned(false);
        session.setStartedAt(LocalDateTime.now());
        session.setLastActivityAt(LocalDateTime.now());
        session.setExpiresAt(LocalDateTime.now().plusSeconds(DEFAULT_SESSION_TTL));
        session.setCreatedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());

        sessionMapper.insert(session);

        // Create session context in Redis
        SessionContext context = createSessionContext(session);
        saveSessionContext(context);

        // Record creation event
        recordEvent(session.getId(), "SESSION_CREATED", null);

        log.info("Created session: {} for user: {}", session.getId(), userId);
        return Result.success(session);
    }

    @Override
    public Result<Session> getSession(String sessionId) {
        Session session = sessionMapper.findById(sessionId).orElse(null);
        if (session == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Session not found");
        }
        return Result.success(session);
    }

    @Override
    public Result<Session> getOrCreateSession(String userId, String channelId, String accountId, String agentId) {
        // Try to find existing active session
        Optional<Session> existing = sessionMapper.findActiveSession(userId, channelId);
        if (existing.isPresent()) {
            return Result.success(existing.get());
        }

        // Create new session
        return createSession(userId, channelId, accountId, agentId);
    }

    @Override
    @Transactional
    public Result<Void> endSession(String sessionId) {
        Session session = sessionMapper.findById(sessionId).orElse(null);
        if (session == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Session not found");
        }

        session.setStatus(SessionStatus.TERMINATED);
        session.setEndedAt(LocalDateTime.now());
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.updateById(session);

        // Clear Redis context
        clearSessionContext(sessionId);

        // Record event
        recordEvent(sessionId, "SESSION_ENDED", null);

        log.info("Session ended: {}", sessionId);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteSession(String sessionId) {
        Session session = sessionMapper.findById(sessionId).orElse(null);
        if (session == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Session not found");
        }

        // Delete events first
        eventMapper.deleteBySessionId(sessionId);

        // Delete session
        sessionMapper.deleteById(sessionId);

        // Clear Redis context
        clearSessionContext(sessionId);

        log.info("Session deleted: {}", sessionId);
        return Result.success();
    }

    // ==================== Session State ====================

    @Override
    public SessionContext getSessionContext(String sessionId) {
        try {
            RBucket<String> bucket = redissonClient.getBucket(SESSION_CONTEXT_KEY_PREFIX + sessionId);
            String json = bucket.get();
            if (json != null) {
                return objectMapper.readValue(json, SessionContext.class);
            }
        } catch (Exception e) {
            log.warn("Failed to get session context from Redis: {}", e.getMessage());
        }

        // Fallback to creating new context
        Session session = sessionMapper.findById(sessionId).orElse(null);
        if (session != null) {
            return createSessionContext(session);
        }

        return null;
    }

    @Override
    public void saveSessionContext(SessionContext context) {
        try {
            RBucket<String> bucket = redissonClient.getBucket(SESSION_CONTEXT_KEY_PREFIX + context.getSessionId());
            String json = objectMapper.writeValueAsString(context);
            bucket.set(json, DEFAULT_SESSION_TTL, TimeUnit.SECONDS);
            log.debug("Saved session context: {}", context.getSessionId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize session context", e);
        }
    }

    @Override
    @Transactional
    public Result<Void> updateSessionStatus(String sessionId, String status) {
        Session session = sessionMapper.findById(sessionId).orElse(null);
        if (session == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Session not found");
        }

        SessionStatus newStatus;
        try {
            newStatus = SessionStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Result.fail(ResultCode.BAD_REQUEST.getCode(), "Invalid status: " + status);
        }

        SessionStatus oldStatus = session.getStatus();
        session.setStatus(newStatus);
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.updateById(session);

        // Record status change event
        recordEvent(sessionId, "STATUS_CHANGED", 
                String.format("{\"from\":\"%s\",\"to\":\"%s\"}", oldStatus, newStatus));

        log.info("Session {} status changed: {} -> {}", sessionId, oldStatus, newStatus);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> touchSession(String sessionId) {
        Session session = sessionMapper.findById(sessionId).orElse(null);
        if (session == null) {
            return Result.fail(ResultCode.NOT_FOUND.getCode(), "Session not found");
        }

        LocalDateTime now = LocalDateTime.now();
        session.setLastActivityAt(now);
        session.setExpiresAt(now.plusSeconds(DEFAULT_SESSION_TTL));
        session.setUpdatedAt(now);

        // Update status to ACTIVE if was IDLE
        if (session.getStatus() == SessionStatus.IDLE) {
            session.setStatus(SessionStatus.ACTIVE);
        }

        sessionMapper.updateById(session);

        // Touch Redis context TTL
        RBucket<String> bucket = redissonClient.getBucket(SESSION_CONTEXT_KEY_PREFIX + sessionId);
        bucket.expire(DEFAULT_SESSION_TTL, TimeUnit.SECONDS);

        return Result.success();
    }

    // ==================== Session Query ====================

    @Override
    public Result<List<Session>> listUserSessions(String userId) {
        List<Session> sessions = sessionMapper.findByUserId(userId);
        return Result.success(sessions);
    }

    @Override
    public Result<List<Session>> listActiveSessions() {
        List<Session> sessions = sessionMapper.findByStatus(SessionStatus.ACTIVE);
        return Result.success(sessions);
    }

    @Override
    public Result<List<Session>> getRecentSessions(String userId, int limit) {
        List<Session> sessions = sessionMapper.findRecentByUser(userId, limit);
        return Result.success(sessions);
    }

    // ==================== Session Events ====================

    @Override
    @Transactional
    public Result<Void> recordEvent(String sessionId, String eventType, String eventData) {
        SessionEvent event = new SessionEvent();
        event.setSessionId(sessionId);
        event.setEventType(eventType);
        event.setEventDataJson(eventData);
        event.setCreatedAt(LocalDateTime.now());

        eventMapper.insert(event);
        log.debug("Recorded event {} for session {}", eventType, sessionId);
        return Result.success();
    }

    @Override
    public Result<List<SessionEvent>> getSessionEvents(String sessionId) {
        List<SessionEvent> events = eventMapper.findBySessionId(sessionId);
        return Result.success(events);
    }

    @Override
    public Result<List<Object>> getSessionTimeline(String sessionId) {
        List<Object> timeline = new ArrayList<>();

        // Add session info
        Session session = sessionMapper.findById(sessionId).orElse(null);
        if (session != null) {
            timeline.add(session);
        }

        // Add events
        List<SessionEvent> events = eventMapper.findBySessionId(sessionId);
        timeline.addAll(events);

        return Result.success(timeline);
    }

    // ==================== Session Maintenance ====================

    @Override
    @Transactional
    public Result<Integer> cleanupExpiredSessions() {
        List<Session> expiredSessions = sessionMapper.findExpiredSessions(LocalDateTime.now());
        
        for (Session session : expiredSessions) {
            session.setStatus(SessionStatus.EXPIRED);
            session.setEndedAt(LocalDateTime.now());
            session.setUpdatedAt(LocalDateTime.now());
            sessionMapper.updateById(session);

            // Clear Redis context
            clearSessionContext(session.getId());

            // Record event
            SessionEvent event = new SessionEvent();
            event.setSessionId(session.getId());
            event.setEventType("SESSION_EXPIRED");
            event.setCreatedAt(LocalDateTime.now());
            eventMapper.insert(event);
        }

        log.info("Cleaned up {} expired sessions", expiredSessions.size());
        return Result.success(expiredSessions.size());
    }

    @Override
    public Result<SessionStats> getSessionStats(String userId) {
        List<Session> sessions = sessionMapper.findByUserId(userId);
        
        long totalSessions = sessions.size();
        long activeSessions = sessions.stream()
                .filter(s -> s.getStatus().isAlive())
                .count();
        long totalMessages = sessions.stream()
                .mapToLong(s -> s.getMessageCount() != null ? s.getMessageCount() : 0)
                .sum();
        long totalTokenUsage = sessions.stream()
                .mapToLong(s -> s.getTokenUsage() != null ? s.getTokenUsage() : 0)
                .sum();

        double avgDuration = sessions.stream()
                .filter(s -> s.getStartedAt() != null && s.getEndedAt() != null)
                .mapToDouble(s -> ChronoUnit.MINUTES.between(s.getStartedAt(), s.getEndedAt()))
                .average()
                .orElse(0.0);

        return Result.success(new SessionStats(
                totalSessions, activeSessions, totalMessages, totalTokenUsage, avgDuration));
    }

    // ==================== Helper Methods ====================

    /**
     * Create session context from session entity
     */
    private SessionContext createSessionContext(Session session) {
        return SessionContext.builder()
                .sessionId(session.getId())
                .userId(session.getUserId())
                .channelId(session.getChannelId())
                .accountId(session.getAccountId())
                .agentId(session.getAgentId())
                .startedAt(session.getStartedAt())
                .lastMessageAt(session.getLastActivityAt())
                .ttlSeconds(DEFAULT_SESSION_TTL)
                .build();
    }

    /**
     * Clear session context from Redis
     */
    private void clearSessionContext(String sessionId) {
        try {
            RBucket<String> bucket = redissonClient.getBucket(SESSION_CONTEXT_KEY_PREFIX + sessionId);
            bucket.delete();
        } catch (Exception e) {
            log.warn("Failed to clear session context from Redis: {}", e.getMessage());
        }
    }

    /**
     * Scheduled job to cleanup expired sessions
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void scheduledCleanup() {
        cleanupExpiredSessions();
    }
}
