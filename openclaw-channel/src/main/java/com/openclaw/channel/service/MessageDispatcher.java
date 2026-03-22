package com.openclaw.channel.service;

import com.openclaw.channel.entity.Channel;
import com.openclaw.channel.entity.MessageLog;
import com.openclaw.channel.service.adapter.ChannelAdapter;
import com.openclaw.common.enums.ChannelType;
import com.openclaw.common.exception.ChannelException;
import com.openclaw.common.model.InboundMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Message Dispatcher - routes messages to appropriate channel adapters and agents
 */
@Slf4j
@Component
public class MessageDispatcher {

    private final Map<ChannelType, ChannelAdapter> adapters = new ConcurrentHashMap<>();
    private final ChannelService channelService;
    private final RabbitTemplate rabbitTemplate;

    // RabbitMQ queue names
    private static final String AGENT_QUEUE = "openclaw.agent.input";
    private static final String SESSION_QUEUE = "openclaw.session.message";

    public MessageDispatcher(ChannelService channelService, RabbitTemplate rabbitTemplate) {
        this.channelService = channelService;
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Register a channel adapter
     */
    public void registerAdapter(ChannelAdapter adapter) {
        if (adapter == null) {
            throw new IllegalArgumentException("Adapter cannot be null");
        }
        
        ChannelType type;
        try {
            type = ChannelType.fromCode(adapter.getChannelType());
        } catch (Exception e) {
            type = ChannelType.CUSTOM;
        }
        
        adapters.put(type, adapter);
        log.info("Registered channel adapter: {} -> {}", type, adapter.getClass().getSimpleName());
    }

    /**
     * Unregister a channel adapter
     */
    public void unregisterAdapter(ChannelType type) {
        adapters.remove(type);
        log.info("Unregistered channel adapter: {}", type);
    }

    /**
     * Get adapter for channel type
     */
    public ChannelAdapter getAdapter(ChannelType type) {
        return adapters.get(type);
    }

    /**
     * Check if adapter exists for channel type
     */
    public boolean hasAdapter(ChannelType type) {
        return adapters.containsKey(type);
    }

    /**
     * Dispatch inbound message from channel
     */
    public void dispatchInbound(InboundMessage message) {
        long startTime = System.currentTimeMillis();
        
        try {
            log.info("Dispatching inbound message from channel: {}, account: {}", 
                    message.getChannelId(), message.getAccountId());

            // 1. Log inbound message
            MessageLog logEntry = new MessageLog();
            logEntry.setChannelId(message.getChannelId());
            logEntry.setAccountId(message.getAccountId());
            logEntry.setMessageType(message.getMessageType());
            logEntry.setContent(message.getContent());
            logEntry.setSenderId(message.getSenderId());
            logEntry.setSenderName(message.getSenderName());
            logEntry.setCorrelationId(message.getCorrelationId());
            logEntry.setMessageTime(message.getTimestamp());
            logEntry.setRawDataJson(message.getRawData());
            
            channelService.logInboundMessage(logEntry);

            // 2. Send to session service for session management
            sendToSessionService(message);

            // 3. Send to agent service for processing
            sendToAgentService(message);

            // 4. Update processing latency
            long latency = System.currentTimeMillis() - startTime;
            channelService.markMessageProcessed(logEntry.getId(), true, null);
            
            log.info("Message dispatched successfully in {}ms", latency);

        } catch (Exception e) {
            log.error("Failed to dispatch message", e);
            throw new ChannelException("Failed to dispatch message: " + e.getMessage(), e);
        }
    }

    /**
     * Dispatch outbound message to channel
     */
    public void dispatchOutbound(String channelId, String accountId, String content, Map<String, Object> metadata) {
        try {
            log.info("Dispatching outbound message to channel: {}, account: {}", channelId, accountId);

            // Get channel info
            Channel channel = channelService.getChannel(channelId).getData();
            if (channel == null || !channel.getEnabled()) {
                throw new ChannelException("Channel not found or disabled: " + channelId);
            }

            // Get adapter
            ChannelAdapter adapter = adapters.get(channel.getType());
            if (adapter == null || !adapter.isEnabled()) {
                throw new ChannelException("No adapter available for channel type: " + channel.getType());
            }

            // Log outbound message
            MessageLog logEntry = new MessageLog();
            logEntry.setChannelId(channelId);
            logEntry.setAccountId(accountId);
            logEntry.setDirection("OUTBOUND");
            logEntry.setMessageType("TEXT");
            logEntry.setContent(content);
            logEntry.setProcessed(true);
            channelService.logOutboundMessage(logEntry);

            // Send via adapter
            adapter.sendMessage(accountId, content, metadata);

            log.info("Outbound message dispatched successfully");

        } catch (Exception e) {
            log.error("Failed to dispatch outbound message", e);
            throw new ChannelException("Failed to dispatch outbound message: " + e.getMessage(), e);
        }
    }

    /**
     * Send message to session service via RabbitMQ
     */
    private void sendToSessionService(InboundMessage message) {
        try {
            rabbitTemplate.convertAndSend(SESSION_QUEUE, message);
            log.debug("Message sent to session service");
        } catch (Exception e) {
            log.warn("Failed to send message to session service: {}", e.getMessage());
            // Continue processing - session service is not critical
        }
    }

    /**
     * Send message to agent service via RabbitMQ
     */
    private void sendToAgentService(InboundMessage message) {
        try {
            rabbitTemplate.convertAndSend(AGENT_QUEUE, message);
            log.debug("Message sent to agent service");
        } catch (Exception e) {
            log.error("Failed to send message to agent service", e);
            throw new ChannelException("Failed to send message to agent service", e);
        }
    }

    /**
     * Get list of registered channel types
     */
    public List<ChannelType> getRegisteredChannelTypes() {
        return List.copyOf(adapters.keySet());
    }

    /**
     * Health check for all adapters
     */
    public Map<ChannelType, Boolean> checkAdapterHealth() {
        Map<ChannelType, Boolean> health = new ConcurrentHashMap<>();
        adapters.forEach((type, adapter) -> {
            try {
                health.put(type, adapter.isEnabled());
            } catch (Exception e) {
                health.put(type, false);
            }
        });
        return health;
    }
}
