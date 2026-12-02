package com.demo.common.core.exception;

import com.demo.common.core.result.CommonResultCode;

/**
 * 系统异常，HTTP 500。
 */
public class SystemException extends BaseException {

    private static final long serialVersionUID = 1L;

    public SystemException(String message) {
        super(CommonResultCode.INTERNAL_ERROR.getCode(), CommonResultCode.INTERNAL_ERROR.getHttpStatus(), message);
    }

    public SystemException(String message, Throwable cause) {
        super(CommonResultCode.INTERNAL_ERROR.getCode(), CommonResultCode.INTERNAL_ERROR.getHttpStatus(), message, cause);
    }
}
