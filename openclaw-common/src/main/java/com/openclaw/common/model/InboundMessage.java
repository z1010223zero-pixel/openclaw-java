package com.openclaw.common.model;

import lombok.Data;
import lombok.Builder;
import java.util.Map;

@Data
@Builder
public class InboundMessage {
    private String id;
    private String channel;
    private String accountId;
    private String peer;
    private String parentPeer;
    private String guildId;
    private String content;
    private String contentType;
    private Map<String, Object> metadata;
    private String sessionId;
    private long timestamp;
}
