package com.openclaw.channel.service;

import com.openclaw.channel.entity.Channel;
import com.openclaw.channel.entity.ChannelAccount;
import com.openclaw.channel.entity.ChannelConfig;
import com.openclaw.channel.entity.MessageLog;
import com.openclaw.common.enums.ChannelType;
import com.openclaw.common.model.Result;

import java.util.List;
import java.util.Optional;

/**
 * Channel Service Interface
 */
public interface ChannelService {

    // ==================== Channel CRUD ====================

    /**
     * Create a new channel
     */
    Result<Channel> createChannel(Channel channel);

    /**
     * Update channel
     */
    Result<Channel> updateChannel(Channel channel);

    /**
     * Delete channel
     */
    Result<Void> deleteChannel(String channelId);

    /**
     * Get channel by ID
     */
    Result<Channel> getChannel(String channelId);

    /**
     * List all channels
     */
    Result<List<Channel>> listChannels();

    /**
     * List enabled channels
     */
    Result<List<Channel>> listEnabledChannels();

    /**
     * List channels by type
     */
    Result<List<Channel>> listChannelsByType(ChannelType type);

    /**
     * Enable/disable channel
     */
    Result<Void> toggleChannel(String channelId, boolean enabled);

    // ==================== Channel Config ====================

    /**
     * Get channel config
     */
    Result<String> getChannelConfig(String channelId, String key);

    /**
     * Set channel config
     */
    Result<Void> setChannelConfig(String channelId, String key, String value);

    /**
     * Get all configs for a channel
     */
    Result<List<ChannelConfig>> getChannelConfigs(String channelId);

    /**
     * Delete channel config
     */
    Result<Void> deleteChannelConfig(String channelId, String key);

    // ==================== Channel Account ====================

    /**
     * Register channel account
     */
    Result<ChannelAccount> registerAccount(ChannelAccount account);

    /**
     * Get account by identifier
     */
    Result<ChannelAccount> getAccount(String channelId, String identifier);

    /**
     * Get account by ID
     */
    Result<ChannelAccount> getAccountById(String accountId);

    /**
     * List accounts for channel
     */
    Result<List<ChannelAccount>> listAccounts(String channelId);

    /**
     * Update account
     */
    Result<ChannelAccount> updateAccount(ChannelAccount account);

    /**
     * Deactivate account
     */
    Result<Void> deactivateAccount(String accountId);

    /**
     * Get accounts by user ID
     */
    Result<List<ChannelAccount>> getAccountsByUserId(String userId);

    // ==================== Message Logging ====================

    /**
     * Log inbound message
     */
    Result<MessageLog> logInboundMessage(MessageLog messageLog);

    /**
     * Log outbound message
     */
    Result<MessageLog> logOutboundMessage(MessageLog messageLog);

    /**
     * Get message history for session
     */
    Result<List<MessageLog>> getMessageHistory(String sessionId);

    /**
     * Get recent messages for account
     */
    Result<List<MessageLog>> getRecentMessages(String accountId, int limit);

    /**
     * Mark message as processed
     */
    Result<Void> markMessageProcessed(String messageId, boolean success, String errorMessage);
}
