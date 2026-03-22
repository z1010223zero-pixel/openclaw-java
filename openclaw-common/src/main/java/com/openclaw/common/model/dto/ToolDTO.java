package com.openclaw.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Tool data transfer object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToolDTO {

    private String id;
    private String name;
    private String description;
    private String category;
    private String type;
    private List<ToolParameterDTO> parameters;
    private List<String> requiredPermissions;
    private boolean sandboxEnabled;
    private Map<String, Object> config;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ToolParameterDTO {
        private String name;
        private String type;
        private String description;
        private boolean required;
        private Object defaultValue;
    }
}
