package com.openclaw.agent.service;

import com.openclaw.common.model.dto.AgentDTO;
import com.openclaw.common.model.dto.TaskDTO;

/**
 * Agent orchestration interface
 * Handles the coordination of agent tasks and execution flow
 */
public interface AgentOrchestrator {

    /**
     * Execute agent task
     */
    TaskDTO executeTask(String agentId, TaskDTO task);

    /**
     * Execute agent with input
     */
    String execute(String agentId, String input);

    /**
     * Execute agent with context
     */
    String executeWithContext(String agentId, String input, java.util.Map<String, Object> context);

    /**
     * Get agent execution status
     */
    TaskDTO getTaskStatus(String taskId);

    /**
     * Cancel running task
     */
    void cancelTask(String taskId);

    /**
     * Stream agent response
     */
    void streamExecute(String agentId, String input, java.util.function.Consumer<String> consumer);

    /**
     * Get agent instance
     */
    AgentDTO getAgent(String agentId);
}
