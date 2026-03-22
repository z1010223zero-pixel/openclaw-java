package com.openclaw.channel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Message log entity - records all channel messages
 */
@Data
@TableName("oc_message_log")
public class MessageLog {

    /**
     * Primary key
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * Channel ID
     */
    private String channelId;

    /**
     * Channel account ID
     */
    private String accountId;

    /**
     * Session ID (if associated with a session)
     */
    private String sessionId;

    /**
     * Message direction (INBOUND, OUTBOUND)
     */
    private String direction;

    /**
     * Message type (TEXT, IMAGE, VOICE, etc.)
     */
    private String messageType;

    /**
     * Message content
     */
    private String content;

    /**
     * Raw message data (JSON)
     */
    @TableField("raw_data")
    private String rawDataJson;

    /**
     * Sender identifier
     */
    private String senderId;

    /**
     * Sender name
     */
    private String senderName;

    /**
     * Recipient identifier
     */
    private String recipientId;

    /**
     * Whether message was processed successfully
     */
    private Boolean processed;

    /**
     * Processing error message if failed
     */
    private String errorMessage;

    /**
     * Processing latency in milliseconds
     */
    private Long processingLatency;

    /**
     * Agent ID that processed this message (if any)
     */
    private String agentId;

    /**
     * Token usage count
     */
    private Integer tokenCount;

    /**
     * Message timestamp from source
     */
    private LocalDateTime messageTime;

    /**
     * Creation time (when logged)
     */
    private LocalDateTime createdAt;

    /**
     * Correlation ID for tracing
     */
    private String correlationId;

    /**
     * Parent message ID (for reply chains)
     */
    private String parentMessageId;
}
