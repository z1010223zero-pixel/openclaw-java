package com.openclaw.channel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Channel configuration entity
 */
@Data
@TableName("oc_channel_config")
public class ChannelConfig {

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
     * Configuration key
     */
    private String configKey;

    /**
     * Configuration value
     */
    private String configValue;

    /**
     * Value type (STRING, INTEGER, BOOLEAN, JSON)
     */
    private String valueType;

    /**
     * Whether this config is encrypted
     */
    private Boolean encrypted;

    /**
     * Description of this config
     */
    private String description;

    /**
     * Creation time
     */
    private LocalDateTime createdAt;

    /**
     * Update time
     */
    private LocalDateTime updatedAt;

    /**
     * Config category (e.g., "webhook", "telegram", "discord")
     */
    private String category;
}
