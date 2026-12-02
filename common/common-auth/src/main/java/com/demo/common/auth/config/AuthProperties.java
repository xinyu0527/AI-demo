package com.demo.common.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 认证相关配置。
 */
@Data
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {

    /**
     * 免登录路径（Ant 风格）。
     */
    private List<String> excludePaths = new ArrayList<>(Arrays.asList(
            "/v1/users/login",
            "/v1/users/register",
            "/error"
    ));
}
