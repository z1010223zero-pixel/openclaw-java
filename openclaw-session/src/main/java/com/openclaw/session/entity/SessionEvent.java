package com.openclaw.session.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Session Event entity - records session lifecycle events
 */
@Data
@TableName("oc_session_event")
public class SessionEvent {

    /**
     * Primary key
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * Session ID
     */
    private String sessionId;

    /**
     * Event type (CREATED, MESSAGE_RECEIVED, MESSAGE_SENT, STATUS_CHANGED, ENDED, ERROR)
     */
    private String eventType;

    /**
     * Event data (JSON)
     */
    @TableField("event_data")
    private String eventDataJson;

    /**
     * Event description
     */
    private String description;

    /**
     * Actor (user, agent, system)
     */
    private String actor;

    /**
     * Correlation ID for tracing
     */
    private String correlationId;

    /**
     * IP address
     */
    private String ipAddress;

    /**
     * Creation time
     */
    private LocalDateTime createdAt;
}
