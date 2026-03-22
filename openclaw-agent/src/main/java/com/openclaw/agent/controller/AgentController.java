package com.openclaw.agent.controller;

import com.openclaw.agent.entity.Agent;
import com.openclaw.agent.entity.AgentConfig;
import com.openclaw.agent.entity.AgentTask;
import com.openclaw.agent.service.AgentService;
import com.openclaw.common.enums.AgentStatus;
import com.openclaw.common.model.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * Agent Management REST Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    // ==================== Agent CRUD ====================

    @PostMapping
    public Result<Agent> createAgent(@RequestBody Agent agent) {
        return agentService.createAgent(agent);
    }

    @PutMapping("/{agentId}")
    public Result<Agent> updateAgent(@PathVariable String agentId, @RequestBody Agent agent) {
        agent.setId(agentId);
        return agentService.updateAgent(agent);
    }

    @DeleteMapping("/{agentId}")
    public Result<Void> deleteAgent(@PathVariable String agentId) {
        return agentService.deleteAgent(agentId);
    }

    @GetMapping("/{agentId}")
    public Result<Agent> getAgent(@PathVariable String agentId) {
        return agentService.getAgent(agentId);
    }

    @GetMapping
    public Result<List<Agent>> listAgents(@RequestParam(required = false) String userId) {
        return agentService.listAgents(userId);
    }

    @PatchMapping("/{agentId}/status")
    public Result<Void> updateStatus(@PathVariable String agentId, @RequestBody Map<String, String> body) {
        AgentStatus status = AgentStatus.fromCode(body.get("status"));
        return agentService.updateAgentStatus(agentId, status);
    }

    // ==================== Agent Execution ====================

    @PostMapping("/{agentId}/process")
    public Result<String> processMessage(@PathVariable String agentId,
                                          @RequestBody ProcessRequest request) {
        return agentService.processMessage(agentId, request.getSessionId(), request.getMessage());
    }

    @PostMapping(value = "/{agentId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamMessage(@PathVariable String agentId,
                                       @RequestBody ProcessRequest request) {
        return agentService.streamMessage(agentId, request.getSessionId(), request.getMessage());
    }

    @GetMapping("/tasks/{taskId}")
    public Result<AgentTask> getTask(@PathVariable String taskId) {
        return agentService.getTask(taskId);
    }

    @GetMapping("/tasks/session/{sessionId}")
    public Result<List<AgentTask>> getTasksBySession(@PathVariable String sessionId) {
        return agentService.getTasksBySession(sessionId);
    }

    // ==================== Agent Config ====================

    @GetMapping("/{agentId}/configs")
    public Result<List<AgentConfig>> getConfigs(@PathVariable String agentId) {
        return agentService.getConfigs(agentId);
    }

    @GetMapping("/{agentId}/configs/{key}")
    public Result<String> getConfig(@PathVariable String agentId, @PathVariable String key) {
        return agentService.getConfig(agentId, key);
    }

    @PutMapping("/{agentId}/configs/{key}")
    public Result<Void> setConfig(@PathVariable String agentId,
                                   @PathVariable String key,
                                   @RequestBody ConfigRequest request) {
        return agentService.setConfig(agentId, key, request.getValue());
    }

    // ==================== Request DTOs ====================

    @lombok.Data
    public static class ProcessRequest {
        private String sessionId;
        private String message;
        private Map<String, Object> options;
    }

    @lombok.Data
    public static class ConfigRequest {
        private String value;
        private String type;
    }
}