package com.demo.common.auth.context;

import com.demo.common.core.exception.UnauthorizedException;
import com.demo.common.core.result.CommonResultCode;

/**
 * 基于 ThreadLocal 的登录用户上下文。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser loginUser) {
        HOLDER.set(loginUser);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser required() {
        LoginUser loginUser = HOLDER.get();
        if (loginUser == null) {
            throw new UnauthorizedException(CommonResultCode.UNAUTHORIZED);
        }
        return loginUser;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
