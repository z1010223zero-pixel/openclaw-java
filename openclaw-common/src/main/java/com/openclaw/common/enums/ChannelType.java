package com.openclaw.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Channel type enumeration
 */
@Getter
@AllArgsConstructor
public enum ChannelType {

    DISCORD("discord", "Discord"),
    TELEGRAM("telegram", "Telegram"),
    WECHAT("wechat", "WeChat"),
    SLACK("slack", "Slack"),
    EMAIL("email", "Email"),
    WEBHOOK("webhook", "Webhook"),
    SMS("sms", "SMS"),
    WHATSAPP("whatsapp", "WhatsApp"),
    WECHAT_WORK("wechat_work", "WeCom"),
    FEISHU("feishu", "Feishu/Lark"),
    LINE("line", "LINE"),
    TWITTER("twitter", "Twitter"),
    GITHUB("github", "GitHub"),
    CUSTOM("custom", "Custom Channel");

    private final String code;
    private final String displayName;

    public static ChannelType fromCode(String code) {
        for (ChannelType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return CUSTOM;
    }
}
