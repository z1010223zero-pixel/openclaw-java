package com.openclaw.common.model;

import lombok.Data;
import lombok.Builder;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class AgentRequest {
    private String sessionId;
    private String agentId;
    private String query;
    private String intent;
    private List<String> skills;
    private Map<String, Object> context;
    private boolean streamResponse;
    private String modelProvider;
    private String modelId;
}
