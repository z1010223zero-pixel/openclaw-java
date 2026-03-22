package com.openclaw.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Message type enumeration
 */
@Getter
@AllArgsConstructor
public enum MessageType {

    // Inbound
    TEXT("text", "Text message"),
    IMAGE("image", "Image message"),
    VOICE("voice", "Voice message"),
    VIDEO("video", "Video message"),
    FILE("file", "File message"),
    LOCATION("location", "Location message"),
    STICKER("sticker", "Sticker message"),
    SYSTEM("system", "System message"),

    // Outbound
    TEXT_RESPONSE("text_response", "Text response"),
    IMAGE_RESPONSE("image_response", "Image response"),
    CARD("card", "Interactive card"),
    BUTTON("button", "Button message"),
    CAROUSEL("carousel", "Carousel message");

    private final String code;
    private final String description;

    public static MessageType fromCode(String code) {
        for (MessageType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        return TEXT;
    }
}
