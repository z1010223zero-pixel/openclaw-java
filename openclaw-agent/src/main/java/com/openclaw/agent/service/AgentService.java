package com.openclaw.agent.service;

import com.openclaw.agent.entity.Agent;
import com.openclaw.agent.entity.AgentConfig;
import com.openclaw.agent.entity.AgentTask;
import com.openclaw.common.enums.AgentStatus;
import com.openclaw.common.model.Result;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * Agent Service Interface
 */
public interface AgentService {

    // ==================== Agent CRUD ====================

    /**
     * Create a new agent
     */
    Result<Agent> createAgent(Agent agent);

    /**
     * Update an existing agent
     */
    Result<Agent> updateAgent(Agent agent);

    /**
     * Delete agent
     */
    Result<Void> deleteAgent(String agentId);

    /**
     * Get agent by ID
     */
    Result<Agent> getAgent(String agentId);

    /**
     * List agents
     */
    Result<List<Agent>> listAgents(String userId);

    /**
     * Update agent status
     */
    Result<Void> updateAgentStatus(String agentId, AgentStatus status);

    // ==================== Agent Execution ====================

    /**
     * Process a message and return response
     */
    Result<String> processMessage(String agentId, String sessionId, String message);

    /**
     * Stream message response
     */
    Flux<String> streamMessage(String agentId, String sessionId, String message);

    /**
     * Create a task
     */
    Result<AgentTask> createTask(Agent agent, String sessionId, String input);

    /**
     * Get task by ID
     */
    Result<AgentTask> getTask(String taskId);

    /**
     * Get tasks by session
     */
    Result<List<AgentTask>> getTasksBySession(String sessionId);

    // ==================== Agent Config ====================

    /**
     * Get config value
     */
    Result<String> getConfig(String agentId, String key);

    /**
     * Set config value
     */
    Result<Void> setConfig(String agentId, String key, String value);

    /**
     * Get all configs for agent
     */
    Result<List<AgentConfig>> getConfigs(String agentId);
}