package com.openclaw.common.model;

import lombok.Data;
import lombok.Builder;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class Memory {
    private String id;
    private String sessionId;
    private String agentId;
    private String content;
    private float[] embedding;
    private String memoryType;
    private double relevanceScore;
    private LocalDateTime createdAt;
    private Map<String, Object> metadata;
}
