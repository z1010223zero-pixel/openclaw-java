package com.openclaw.common.exception;

import com.openclaw.common.enums.ResultCode;
import lombok.Getter;

/**
 * Base exception for OpenClaw application
 */
@Getter
public class OpenClawException extends RuntimeException {

    private final int code;
    private final String message;

    public OpenClawException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    public OpenClawException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public OpenClawException(String message) {
        super(message);
        this.code = ResultCode.INTERNAL_ERROR.getCode();
        this.message = message;
    }

    public OpenClawException(String message, Throwable cause) {
        super(message, cause);
        this.code = ResultCode.INTERNAL_ERROR.getCode();
        this.message = message;
    }
}
