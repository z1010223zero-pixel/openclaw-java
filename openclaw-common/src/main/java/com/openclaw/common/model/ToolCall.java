package com.openclaw.common.model;

import lombok.Data;
import lombok.Builder;
import java.util.Map;

@Data
@Builder
public class ToolCall {
    private String id;
    private String toolName;
    private Map<String, Object> parameters;
    private String callType;
}
