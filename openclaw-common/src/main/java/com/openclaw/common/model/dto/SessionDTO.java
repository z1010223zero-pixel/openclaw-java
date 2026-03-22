package com.openclaw.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Session data transfer object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessionDTO {

    private String id;
    private String agentId;
    private String userId;
    private String channelType;
    private String channelAccountId;
    private String status;
    private Map<String, Object> context;
    private Map<String, Object> metadata;
    private Integer messageCount;
    private LocalDateTime startedAt;
    private LocalDateTime lastActivityAt;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
