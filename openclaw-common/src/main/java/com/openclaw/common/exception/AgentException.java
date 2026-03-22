package com.openclaw.common.exception;

public class AgentException extends OpenClawException {
    public AgentException(String message) {
        super(2001, message);
    }
}
