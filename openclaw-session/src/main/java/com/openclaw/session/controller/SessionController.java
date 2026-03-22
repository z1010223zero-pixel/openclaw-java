package com.openclaw.session.controller;

import com.openclaw.common.model.Result;
import com.openclaw.session.entity.Session;
import com.openclaw.session.entity.SessionContext;
import com.openclaw.session.entity.SessionEvent;
import com.openclaw.session.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Session Management REST Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    // ==================== Session Lifecycle ====================

    @PostMapping
    public Result<Session> createSession(@RequestBody CreateSessionRequest request) {
        return sessionService.createSession(
                request.getUserId(),
                request.getChannelId(),
                request.getAccountId(),
                request.getAgentId()
        );
    }

    @GetMapping("/{sessionId}")
    public Result<Session> getSession(@PathVariable String sessionId) {
        return sessionService.getSession(sessionId);
    }

    @PostMapping("/get-or-create")
    public Result<Session> getOrCreateSession(@RequestBody CreateSessionRequest request) {
        return sessionService.getOrCreateSession(
                request.getUserId(),
                request.getChannelId(),
                request.getAccountId(),
                request.getAgentId()
        );
    }

    @DeleteMapping("/{sessionId}")
    public Result<Void> endSession(@PathVariable String sessionId) {
        return sessionService.endSession(sessionId);
    }

    @DeleteMapping("/{sessionId}/permanent")
    public Result<Void> deleteSession(@PathVariable String sessionId) {
        return sessionService.deleteSession(sessionId);
    }

    // ==================== Session State ====================

    @GetMapping("/{sessionId}/context")
    public Result<SessionContext> getSessionContext(@PathVariable String sessionId) {
        SessionContext context = sessionService.getSessionContext(sessionId);
        if (context == null) {
            return Result.fail(404, "Session context not found");
        }
        return Result.success(context);
    }

    @PutMapping("/{sessionId}/context")
    public Result<Void> saveSessionContext(@PathVariable String sessionId, 
                                            @RequestBody SessionContext context) {
        context.setSessionId(sessionId);
        sessionService.saveSessionContext(context);
        return Result.success();
    }

    @PatchMapping("/{sessionId}/status")
    public Result<Void> updateStatus(@PathVariable String sessionId, 
                                      @RequestBody Map<String, String> body) {
        return sessionService.updateSessionStatus(sessionId, body.get("status"));
    }

    @PostMapping("/{sessionId}/touch")
    public Result<Void> touchSession(@PathVariable String sessionId) {
        return sessionService.touchSession(sessionId);
    }

    // ==================== Session Query ====================

    @GetMapping("/user/{userId}")
    public Result<List<Session>> listUserSessions(@PathVariable String userId) {
        return sessionService.listUserSessions(userId);
    }

    @GetMapping("/active")
    public Result<List<Session>> listActiveSessions() {
        return sessionService.listActiveSessions();
    }

    @GetMapping("/user/{userId}/recent")
    public Result<List<Session>> getRecentSessions(@PathVariable String userId,
                                                     @RequestParam(defaultValue = "10") int limit) {
        return sessionService.getRecentSessions(userId, limit);
    }

    // ==================== Session Events ====================

    @PostMapping("/{sessionId}/events")
    public Result<Void> recordEvent(@PathVariable String sessionId, 
                                     @RequestBody EventRequest request) {
        return sessionService.recordEvent(sessionId, request.getEventType(), request.getEventData());
    }

    @GetMapping("/{sessionId}/events")
    public Result<List<SessionEvent>> getSessionEvents(@PathVariable String sessionId) {
        return sessionService.getSessionEvents(sessionId);
    }

    @GetMapping("/{sessionId}/timeline")
    public Result<List<Object>> getSessionTimeline(@PathVariable String sessionId) {
        return sessionService.getSessionTimeline(sessionId);
    }

    // ==================== Session Maintenance ====================

    @PostMapping("/cleanup")
    public Result<Integer> cleanupExpiredSessions() {
        return sessionService.cleanupExpiredSessions();
    }

    @GetMapping("/stats/{userId}")
    public Result<SessionService.SessionStats> getSessionStats(@PathVariable String userId) {
        return sessionService.getSessionStats(userId);
    }

    // ==================== Request DTOs ====================

    @lombok.Data
    public static class CreateSessionRequest {
        private String userId;
        private String channelId;
        private String accountId;
        private String agentId;
    }

    @lombok.Data
    public static class EventRequest {
        private String eventType;
        private String eventData;
    }
}
