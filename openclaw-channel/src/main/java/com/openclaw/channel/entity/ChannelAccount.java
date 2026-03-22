package com.openclaw.channel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Channel account entity - represents an account bound to a channel
 */
@Data
@TableName("oc_channel_account")
public class ChannelAccount {

    /**
     * Primary key
     */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * Channel ID
     */
    private String channelId;

    /**
     * Account identifier on the channel (e.g., telegram chat_id, discord user_id)
     */
    private String accountIdentifier;

    /**
     * Account display name
     */
    private String displayName;

    /**
     * Account type (USER, GROUP, CHANNEL, BOT)
     */
    private String accountType;

    /**
     * User ID in OpenClaw system
     */
    private String userId;

    /**
     * Whether this account is active
     */
    private Boolean active;

    /**
     * Whether to receive notifications
     */
    private Boolean notificationsEnabled;

    /**
     * Auto-reply enabled for this account
     */
    private Boolean autoReply;

    /**
     * Custom settings (JSON)
     */
    @TableField("settings")
    private String settingsJson;

    /**
     * Last message received time
     */
    private LocalDateTime lastMessageAt;

    /**
     * Total messages received
     */
    private Long messageCount;

    /**
     * Creation time
     */
    private LocalDateTime createdAt;

    /**
     * Update time
     */
    private LocalDateTime updatedAt;
}
