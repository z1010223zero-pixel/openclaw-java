package com.openclaw.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.openclaw.common.enums.AgentStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent entity - represents an AI agent configuration
 */
@Data
@TableName("oc_agent")
public class Agent {

    /**
     * Primary key
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * Agent name
     */
    private String name;

    /**
     * Agent description
     */
    private String description;

    /**
     * Agent type (CHAT, TASK, WORKFLOW, etc.)
     */
    private String type;

    /**
     * Current status
     */
    private AgentStatus status;

    /**
     * System prompt/instructions
     */
    private String systemPrompt;

    /**
     * Welcome message
     */
    private String welcomeMessage;

    /**
     * Model provider (openai, anthropic, local, etc.)
     */
    private String modelProvider;

    /**
     * Model name
     */
    private String modelName;

    /**
     * Model configuration (JSON)
     */
    @TableField("model_config")
    private String modelConfigJson;

    /**
     * Agent capabilities/skills (JSON array)
     */
    @TableField("capabilities")
    private String capabilitiesJson;

    /**
     * Tool IDs (comma-separated)
     */
    private String toolIds;

    /**
     * Memory strategy (short_term, long_term, vector, etc.)
     */
    private String memoryStrategy;

    /**
     * Max conversation turns
     */
    private Integer maxTurns;

    /**
     * Max tokens per response
     */
    private Integer maxTokens;

    /**
     * Temperature setting
     */
    private Double temperature;

    /**
     * Agent owner user ID
     */
    private String ownerId;

    /**
     * Whether agent is public
     */
    private Boolean isPublic;

    /**
     * Whether agent is default for new sessions
     */
    private Boolean isDefault;

    /**
     * Rate limit for this agent (requests per minute)
     */
    private Integer rateLimit;

    /**
     * Agent metadata (JSON)
     */
    @TableField("metadata")
    private String metadataJson;

    /**
     * Avatar URL
     */
    private String avatarUrl;

    /**
     * Tags (comma-separated)
     */
    private String tags;

    /**
     * Usage statistics - total sessions
     */
    private Long totalSessions;

    /**
     * Usage statistics - total messages
     */
    private Long totalMessages;

    /**
     * Usage statistics - total token usage
     */
    private Long totalTokenUsage;

    /**
     * Creation time
     */
    private LocalDateTime createdAt;

    /**
     * Update time
     */
    private LocalDateTime updatedAt;

    /**
     * Last used time
     */
    private LocalDateTime lastUsedAt;
}
