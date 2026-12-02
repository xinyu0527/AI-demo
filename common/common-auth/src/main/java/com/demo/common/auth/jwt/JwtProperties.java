package com.demo.common.auth.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * JWT 配置。
 */
@Data
@ConfigurationProperties(prefix = "auth.jwt")
public class JwtProperties {

    /**
     * 签名密钥，长度至少 32 字节。
     */
    private String secret;

    /**
     * 过期时间（秒）。
     */
    private long expireSeconds = 7200L;

    /**
     * 令牌头名称。
     */
    private String headerName = "Authorization";

    /**
     * 令牌前缀。
     */
    private String tokenPrefix = "Bearer ";
}
