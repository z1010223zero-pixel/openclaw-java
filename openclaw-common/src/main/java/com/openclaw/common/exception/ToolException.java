package com.openclaw.common.exception;

public class ToolException extends OpenClawException {
    public ToolException(String message) {
        super(3001, message);
    }
}
