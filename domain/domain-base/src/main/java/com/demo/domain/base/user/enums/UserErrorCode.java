package com.demo.domain.base.user.enums;

import com.demo.common.core.result.IResultCode;

/**
 * 用户领域错误码。
 */
public enum UserErrorCode implements IResultCode {

    USERNAME_EXISTS(1001, "用户名已存在", 409),
    PHONE_EXISTS(1002, "手机号已注册", 409),
    INVALID_CREDENTIALS(1003, "用户名或密码错误", 401),
    USER_DISABLED(1004, "账号已被禁用", 403),
    USER_NOT_FOUND(1005, "用户不存在", 404);

    private final int code;
    private final String message;
    private final int httpStatus;

    UserErrorCode(int code, String message, int httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public int getHttpStatus() {
        return httpStatus;
    }
}
