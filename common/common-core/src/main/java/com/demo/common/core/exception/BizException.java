package com.demo.common.core.exception;

import com.demo.common.core.result.CommonResultCode;
import com.demo.common.core.result.IResultCode;

/**
 * 通用业务异常，默认 HTTP 400。
 */
public class BizException extends BaseException {

    private static final long serialVersionUID = 1L;

    public BizException(String message) {
        super(CommonResultCode.BAD_REQUEST.getCode(), CommonResultCode.BAD_REQUEST.getHttpStatus(), message);
    }

    public BizException(IResultCode resultCode) {
        super(resultCode);
    }

    public BizException(IResultCode resultCode, String message) {
        super(resultCode.getCode(), resultCode.getHttpStatus(), message);
    }
}
