package com.openclaw.common.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Skill data transfer object
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillDTO {

    private String id;
    private String name;
    private String description;
    private String version;
    private String category;
    private List<String> triggers;
    private List<String> keywords;
    private Map<String, Object> metadata;
    private String status;
    private String owner;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
