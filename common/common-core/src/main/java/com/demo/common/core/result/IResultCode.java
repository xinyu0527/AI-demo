package com.demo.common.core.result;

/**
 * 统一结果码契约。
 */
public interface IResultCode {

    int getCode();

    String getMessage();

    int getHttpStatus();
}
