package com.openclaw.channel.service.adapter;

/**
 * Channel adapter interface for different messaging platforms
 */
public interface ChannelAdapter {

    /**
     * Get channel type
     */
    String getChannelType();

    /**
     * Check if the adapter is enabled
     */
    boolean isEnabled();

    /**
     * Send message to channel
     */
    void sendMessage(String accountId, String content, Object metadata);

    /**
     * Send rich message to channel
     */
    void sendRichMessage(String accountId, String content, Object richContent, Object metadata);

    /**
     * Handle incoming message from channel
     */
    Object handleInboundMessage(Object rawMessage);

    /**
     * Initialize channel adapter
     */
    void initialize();

    /**
     * Shutdown channel adapter
     */
    void shutdown();
}
