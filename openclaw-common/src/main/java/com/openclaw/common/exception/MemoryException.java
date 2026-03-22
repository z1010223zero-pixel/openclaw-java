package com.openclaw.common.exception;

public class MemoryException extends OpenClawException {
    public MemoryException(String message) {
        super(4001, message);
    }
}
