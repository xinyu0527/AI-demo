package com.demo.common.core.result;

/**
 * 通用结果码。
 */
public enum CommonResultCode implements IResultCode {

    SUCCESS(200, "success", 200),
    BAD_REQUEST(400, "请求参数错误", 400),
    UNAUTHORIZED(401, "未登录或登录已过期", 401),
    FORBIDDEN(403, "没有访问权限", 403),
    NOT_FOUND(404, "资源不存在", 404),
    METHOD_NOT_ALLOWED(405, "请求方法不支持", 405),
    INTERNAL_ERROR(500, "系统繁忙，请稍后重试", 500);

    private final int code;
    private final String message;
    private final int httpStatus;

    CommonResultCode(int code, String message, int httpStatus) {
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
