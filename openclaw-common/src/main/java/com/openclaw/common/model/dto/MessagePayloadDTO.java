package com.openclaw.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Message payload DTO for message handling
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessagePayloadDTO {

    /**
     * Unique message ID
     */
    private String messageId;

    /**
     * Session ID
     */
    private String sessionId;

    /**
     * Agent ID
     */
    private String agentId;

    /**
     * User ID
     */
    private String userId;

    /**
     * Channel type
     */
    private String channelType;

    /**
     * Channel account ID
     */
    private String channelAccountId;

    /**
     * Message type
     */
    private String messageType;

    /**
     * Message content
     */
    private String content;

    /**
     * Message metadata
     */
    private Map<String, Object> metadata;

    /**
     * Raw message (original format)
     */
    private Map<String, Object> rawMessage;

    /**
     * Message timestamp
     */
    private LocalDateTime timestamp;

    /**
     * Whether it's an inbound message
     */
    private boolean inbound;
}
