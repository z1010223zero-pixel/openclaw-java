package com.openclaw.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent Execution entity - records agent execution steps
 */
@Data
@TableName("oc_agent_execution")
public class AgentExecution {

    /**
     * Primary key
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * Task ID
     */
    private String taskId;

    /**
     * Agent ID
     */
    private String agentId;

    /**
     * Session ID
     */
    private String sessionId;

    /**
     * Execution step/phase
     */
    private String step;

    /**
     * Step type (PROMPT, COMPLETION, TOOL, MEMORY, etc.)
     */
    private String stepType;

    /**
     * Step order
     */
    private Integer stepOrder;

    /**
     * Input to this step
     */
    @TableField("input")
    private String inputJson;

    /**
     * Output from this step
     */
    @TableField("output")
    private String outputJson;

    /**
     * Token usage for this step
     */
    private Integer tokenUsage;

    /**
     * Step latency in milliseconds
     */
    private Long latencyMs;

    /**
     * Whether step was successful
     */
    private Boolean success;

    /**
     * Error message if failed
     */
    private String errorMessage;

    /**
     * Model used (if applicable)
     */
    private String modelUsed;

    /**
     * Temperature used
     */
    private Double temperature;

    /**
     * Tool name (if tool execution)
     */
    private String toolName;

    /**
     * Tool result (if tool execution)
     */
    private String toolResult;

    /**
     * Creation time
     */
    private LocalDateTime createdAt;
}
