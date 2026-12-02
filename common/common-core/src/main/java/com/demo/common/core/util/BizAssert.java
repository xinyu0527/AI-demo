package com.demo.common.core.util;

import com.demo.common.core.exception.BizException;

/**
 * 业务断言工具。
 */
public final class BizAssert {

    private BizAssert() {
    }

    public static void isTrue(boolean expression, String message) {
        if (!expression) {
            throw new BizException(message);
        }
    }

    public static void notNull(Object object, String message) {
        isTrue(object != null, message);
    }

    public static void notBlank(String text, String message) {
        isTrue(text != null && !text.trim().isEmpty(), message);
    }
}
