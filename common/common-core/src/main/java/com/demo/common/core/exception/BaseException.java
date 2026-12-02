package com.demo.common.core.exception;

import com.demo.common.core.result.IResultCode;

/**
 * 业务异常基类，携带结果码与 HTTP 状态。
 */
public class BaseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;
    private final int httpStatus;

    public BaseException(IResultCode resultCode) {
        this(resultCode.getCode(), resultCode.getHttpStatus(), resultCode.getMessage());
    }

    public BaseException(int code, int httpStatus, String message) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public BaseException(int code, int httpStatus, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public int getCode() {
        return code;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
