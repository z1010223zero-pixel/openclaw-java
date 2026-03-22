package com.openclaw.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent Task entity - represents a task assigned to an agent
 */
@Data
@TableName("oc_agent_task")
public class AgentTask {

    /**
     * Primary key
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * Agent ID
     */
    private String agentId;

    /**
     * Session ID
     */
    private String sessionId;

    /**
     * User ID
     */
    private String userId;

    /**
     * Task type (CHAT, ANALYSIS, GENERATION, TOOL_CALL, etc.)
     */
    private String taskType;

    /**
     * Task priority (1-10, higher = more important)
     */
    private Integer priority;

    /**
     * Task status (PENDING, RUNNING, COMPLETED, FAILED, CANCELLED)
     */
    private String status;

    /**
     * Task input/prompt
     */
    private String input;

    /**
     * Input parameters (JSON)
     */
    @TableField("input_params")
    private String inputParamsJson;

    /**
     * Task result (JSON)
     */
    @TableField("result")
    private String resultJson;

    /**
     * Error message if failed
     */
    private String errorMessage;

    /**
     * Task start time
     */
    private LocalDateTime startedAt;

    /**
     * Task completion time
     */
    private LocalDateTime completedAt;

    /**
     * Execution timeout in seconds
     */
    private Integer timeoutSeconds;

    /**
     * Token usage for this task
     */
    private Integer tokenUsage;

    /**
     * Cost in credits
     */
    private Double cost;

    /**
     * Correlation ID for tracing
     */
    private String correlationId;

    /**
     * Parent task ID (for subtasks)
     */
    private String parentTaskId;

    /**
     * Number of retries
     */
    private Integer retryCount;

    /**
     * Max retries allowed
     */
    private Integer maxRetries;

    /**
     * Creation time
     */
    private LocalDateTime createdAt;

    /**
     * Update time
     */
    private LocalDateTime updatedAt;
}
