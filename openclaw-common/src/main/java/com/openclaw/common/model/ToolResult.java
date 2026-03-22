package com.openclaw.common.model;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class ToolResult {
    private String toolCallId;
    private boolean success;
    private String content;
    private String error;
    private long executionTimeMs;
}
