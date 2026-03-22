package com.openclaw.session.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.openclaw.common.enums.SessionStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Session entity - represents a user session
 */
@Data
@TableName("oc_session")
public class Session {

    /**
     * Primary key
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * User ID
     */
    private String userId;

    /**
     * Channel ID
     */
    private String channelId;

    /**
     * Channel account ID
     */
    private String accountId;

    /**
     * Agent ID (optional)
     */
    private String agentId;

    /**
     * Session title/name
     */
    private String title;

    /**
     * Current session status
     */
    private SessionStatus status;

    /**
     * Session context data (JSON)
     */
    @TableField("context")
    private String contextJson;

    /**
     * Session metadata (JSON)
     */
    @TableField("metadata")
    private String metadataJson;

    /**
     * IP address
     */
    private String ipAddress;

    /**
     * User agent
     */
    private String userAgent;

    /**
     * Session start time
     */
    private LocalDateTime startedAt;

    /**
     * Last activity time
     */
    private LocalDateTime lastActivityAt;

    /**
     * Session expiration time
     */
    private LocalDateTime expiresAt;

    /**
     * Session end time (if closed)
     */
    private LocalDateTime endedAt;

    /**
     * Total message count
     */
    private Integer messageCount;

    /**
     * Total token usage
     */
    private Long tokenUsage;

    /**
     * Error count
     */
    private Integer errorCount;

    /**
     * Whether session is pinned
     */
    private Boolean pinned;

    /**
     * Tags (comma-separated)
     */
    private String tags;

    /**
     * Creation time
     */
    private LocalDateTime createdAt;

    /**
     * Update time
     */
    private LocalDateTime updatedAt;
}
