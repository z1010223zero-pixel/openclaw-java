package com.openclaw.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Memory record DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemoryRecordDTO {

    /**
     * Memory ID
     */
    private String id;

    /**
     * User ID
     */
    private String userId;

    /**
     * Agent ID
     */
    private String agentId;

    /**
     * Session ID
     */
    private String sessionId;

    /**
     * Memory type (short_term, long_term, working, episodic, semantic)
     */
    private String type;

    /**
     * Memory content
     */
    private String content;

    /**
     * Embedding vector (for semantic search)
     */
    private List<Float> embedding;

    /**
     * Importance score (0-1)
     */
    private Float importance;

    /**
     * Memory metadata
     */
    private Map<String, Object> metadata;

    /**
     * Tags
     */
    private List<String> tags;

    /**
     * References to other memories
     */
    private List<String> references;

    /**
     * Created timestamp
     */
    private LocalDateTime createdAt;

    /**
     * Last accessed timestamp
     */
    private LocalDateTime lastAccessedAt;

    /**
     * Updated timestamp
     */
    private LocalDateTime updatedAt;

    /**
     * Expires at (for short-term memories)
     */
    private LocalDateTime expiresAt;
}
