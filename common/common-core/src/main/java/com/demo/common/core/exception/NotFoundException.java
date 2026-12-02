package com.demo.common.core.exception;

import com.demo.common.core.result.CommonResultCode;
import com.demo.common.core.result.IResultCode;

/**
 * 资源不存在，HTTP 404。
 */
public class NotFoundException extends BaseException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String message) {
        super(CommonResultCode.NOT_FOUND.getCode(), CommonResultCode.NOT_FOUND.getHttpStatus(), message);
    }

    public NotFoundException(IResultCode resultCode) {
        super(resultCode);
    }
}
