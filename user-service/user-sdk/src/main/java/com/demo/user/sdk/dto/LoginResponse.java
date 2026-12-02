package com.demo.user.sdk.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 登录响应。
 */
@Data
public class LoginResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String token;
    private String tokenType;
    private long expiresIn;
    private UserDTO user;
}
