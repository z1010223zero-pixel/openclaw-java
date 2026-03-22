package com.openclaw.common.model;

import lombok.Data;
import lombok.Builder;
import java.util.List;

@Data
@Builder
public class AgentResponse {
    private String sessionId;
    private String content;
    private List<ToolCall> toolCalls;
    private List<String> memoriesUsed;
    private List<String> skillsUsed;
    private boolean finished;
    private String finishReason;
}
