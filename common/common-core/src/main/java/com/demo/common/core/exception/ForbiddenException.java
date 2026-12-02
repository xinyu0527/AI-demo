package com.demo.common.core.exception;

import com.demo.common.core.result.CommonResultCode;
import com.demo.common.core.result.IResultCode;

/**
 * 无权限/账号禁用，HTTP 403。
 */
public class ForbiddenException extends BaseException {

    private static final long serialVersionUID = 1L;

    public ForbiddenException(String message) {
        super(CommonResultCode.FORBIDDEN.getCode(), CommonResultCode.FORBIDDEN.getHttpStatus(), message);
    }

    public ForbiddenException(IResultCode resultCode) {
        super(resultCode);
    }
}
