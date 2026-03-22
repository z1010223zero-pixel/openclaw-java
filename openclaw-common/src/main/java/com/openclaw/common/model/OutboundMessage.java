package com.openclaw.common.model;

import lombok.Data;
import lombok.Builder;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class OutboundMessage {
    private String id;
    private String channel;
    private String peer;
    private String content;
    private String contentType;
    private List<String> attachments;
    private Map<String, Object> metadata;
    private String replyToMessageId;
}
