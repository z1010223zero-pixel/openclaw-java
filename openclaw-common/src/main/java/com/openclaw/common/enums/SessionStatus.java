package com.openclaw.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Session status enumeration
 */
@Getter
@AllArgsConstructor
public enum SessionStatus {

    ACTIVE("active", "Session is active"),
    IDLE("idle", "Session is idle"),
    EXPIRED("expired", "Session has expired"),
    TERMINATED("terminated", "Session was terminated"),
    SUSPENDED("suspended", "Session is suspended");

    private final String code;
    private final String description;

    public static SessionStatus fromCode(String code) {
        for (SessionStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        return EXPIRED;
    }

    public boolean isAlive() {
        return this == ACTIVE || this == IDLE;
    }
}
