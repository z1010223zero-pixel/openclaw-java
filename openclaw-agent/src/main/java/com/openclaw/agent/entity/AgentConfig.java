package com.openclaw.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent Config entity - stores agent configuration key-value pairs
 */
@Data
@TableName("oc_agent_config")
public class AgentConfig {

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
     * Config key
     */
    private String configKey;

    /**
     * Config value
     */
    private String configValue;

    /**
     * Value type (STRING, INTEGER, DOUBLE, BOOLEAN, JSON)
     */
    private String valueType;

    /**
     * Whether this config is sensitive (encrypted)
     */
    private Boolean encrypted;

    /**
     * Config category (model, safety, prompt, tool, etc.)
     */
    private String category;

    /**
     * Description
     */
    private String description;

    /**
     * Sort order
     */
    private Integer sortOrder;

    /**
     * Creation time
     */
    private LocalDateTime createdAt;

    /**
     * Update time
     */
    private LocalDateTime updatedAt;
}
