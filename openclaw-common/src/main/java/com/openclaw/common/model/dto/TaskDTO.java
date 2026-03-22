package com.openclaw.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Task DTO for agent task management
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskDTO {

    /**
     * Task ID
     */
    private String id;

    /**
     * Agent ID
     */
    private String agentId;

    /**
     * Session ID
     */
    private String sessionId;

    /**
     * Task type
     */
    private String type;

    /**
     * Task description
     */
    private String description;

    /**
     * Task input
     */
    private Map<String, Object> input;

    /**
     * Task output
     */
    private Map<String, Object> output;

    /**
     * Task status
     */
    private String status;

    /**
     * Task priority (1-10)
     */
    private Integer priority;

    /**
     * Sub-tasks
     */
    private List<String> subtaskIds;

    /**
     * Error message if failed
     */
    private String errorMessage;

    /**
     * Retry count
     */
    private Integer retryCount;

    /**
     * Max retries
     */
    private Integer maxRetries;

    /**
     * Execution start time
     */
    private LocalDateTime startedAt;

    /**
     * Execution end time
     */
    private LocalDateTime completedAt;

    /**
     * Created timestamp
     */
    private LocalDateTime createdAt;

    /**
     * Updated timestamp
     */
    private LocalDateTime updatedAt;
}
