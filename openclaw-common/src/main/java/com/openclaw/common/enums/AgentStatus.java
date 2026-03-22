package com.openclaw.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Agent status enumeration
 */
@Getter
@AllArgsConstructor
public enum AgentStatus {

    ACTIVE("active", "Agent is active and ready"),
    INACTIVE("inactive", "Agent is inactive"),
    SUSPENDED("suspended", "Agent is temporarily suspended"),
    ERROR("error", "Agent encountered an error"),
    INITIALIZING("initializing", "Agent is being initialized"),
    DESTROYED("destroyed", "Agent has been destroyed");

    private final String code;
    private final String description;

    public static AgentStatus fromCode(String code) {
        for (AgentStatus status : values()) {
            if (status.code.equalsIgnoreCase(code)) {
                return status;
            }
        }
        return INACTIVE;
    }

    public boolean isAvailable() {
        return this == ACTIVE;
    }
}
