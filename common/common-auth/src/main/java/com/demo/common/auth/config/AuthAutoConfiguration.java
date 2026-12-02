package com.demo.common.auth.config;

import com.demo.common.auth.crypto.BCryptPasswordEncoder;
import com.demo.common.auth.interceptor.AuthInterceptor;
import com.demo.common.auth.jwt.JwtProperties;
import com.demo.common.auth.jwt.JwtTokenService;
import com.demo.common.core.security.PasswordEncoder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 认证能力自动配置：JWT、密码加密、登录拦截器。
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties({JwtProperties.class, AuthProperties.class})
public class AuthAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtTokenService jwtTokenService(JwtProperties jwtProperties) {
        return new JwtTokenService(jwtProperties);
    }

    @Bean
    @ConditionalOnMissingBean(PasswordEncoder.class)
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @ConditionalOnMissingBean
    public AuthInterceptor authInterceptor(JwtTokenService jwtTokenService,
                                           JwtProperties jwtProperties,
                                           AuthProperties authProperties) {
        return new AuthInterceptor(jwtTokenService, jwtProperties, authProperties);
    }

    @Bean
    public WebMvcConfigurer authWebMvcConfigurer(AuthInterceptor authInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(authInterceptor).addPathPatterns("/**").order(0);
            }
        };
    }
}
