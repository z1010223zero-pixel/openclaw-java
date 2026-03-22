package com.openclaw.common.exception;

public class ChannelException extends OpenClawException {
    public ChannelException(String message) {
        super(1001, message);
    }
}
