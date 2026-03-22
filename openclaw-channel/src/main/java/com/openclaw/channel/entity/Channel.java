package com.openclaw.channel.entity;

import com.openclaw.common.enums.ChannelType;
import com.openclaw.common.model.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Channel entity - represents a messaging channel
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("oc_channel")
public class Channel extends BaseEntity {

    /**
     * Channel name
     */
    private String name;

    /**
     * Channel type (TELEGRAM, DISCORD, etc.)
     */
    private ChannelType type;

    /**
     * Channel description
     */
    private String description;

    /**
     * Whether channel is enabled
     */
    private Boolean enabled;

    /**
     * Webhook URL for receiving messages (optional)
     */
    private String webhookUrl;

    /**
     * Callback URL for channel callbacks
     */
    private String callbackUrl;

    /**
     * Bot token or API key
     */
    private String botToken;

    /**
     * Whether to auto-reply to messages
     */
    private Boolean autoReply;

    /**
     * Default agent ID for this channel
     */
    private String defaultAgentId;

    /**
     * Channel owner user ID
     */
    private String ownerId;

    /**
     * Channel settings (JSON)
     */
    @TableField("settings")
    private String settingsJson;

    /**
     * Rate limit for this channel (requests per minute)
     */
    private Integer rateLimit;

    /**
     * Maximum message length
     */
    private Integer maxMessageLength;

    /**
     * Supported message types (comma-separated)
     */
    private String supportedTypes;

    /**
     * Whether to record message logs
     */
    private Boolean logEnabled;

    /**
     * Priority (higher = processed first)
     */
    private Integer priority;
}
