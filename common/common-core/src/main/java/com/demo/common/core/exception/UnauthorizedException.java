package com.demo.common.core.exception;

import com.demo.common.core.result.CommonResultCode;
import com.demo.common.core.result.IResultCode;

/**
 * 未登录/凭证无效，HTTP 401。
 */
public class UnauthorizedException extends BaseException {

    private static final long serialVersionUID = 1L;

    public UnauthorizedException(String message) {
        super(CommonResultCode.UNAUTHORIZED.getCode(), CommonResultCode.UNAUTHORIZED.getHttpStatus(), message);
    }

    public UnauthorizedException(IResultCode resultCode) {
        super(resultCode);
    }
}
