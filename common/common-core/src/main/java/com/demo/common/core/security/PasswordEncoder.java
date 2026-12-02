package com.demo.common.core.security;

/**
 * 密码加密抽象，领域层只依赖该接口。
 */
public interface PasswordEncoder {

    String encode(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
