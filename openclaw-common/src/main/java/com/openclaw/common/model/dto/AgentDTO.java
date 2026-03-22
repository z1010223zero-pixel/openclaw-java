package com.openclaw.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Agent data transfer object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AgentDTO {

    private String id;
    private String name;
    private String description;
    private String avatar;
    private String persona;
    private String modelProvider;
    private String modelId;
    private List<String> capabilities;
    private List<String> skillIds;
    private List<String> toolIds;
    private Map<String, Object> config;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
