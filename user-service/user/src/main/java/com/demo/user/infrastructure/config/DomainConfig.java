package com.demo.user.infrastructure.config;

import com.demo.common.core.security.PasswordEncoder;
import com.demo.domain.base.user.UserDomainService;
import com.demo.domain.base.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 领域服务装配：domain 模块保持无 Spring 注解。
 */
@Configuration(proxyBeanMethods = false)
public class DomainConfig {

    @Bean
    public UserDomainService userDomainService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return new UserDomainService(userRepository, passwordEncoder);
    }
}
