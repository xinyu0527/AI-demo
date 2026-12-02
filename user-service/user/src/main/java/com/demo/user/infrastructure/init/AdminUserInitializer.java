package com.demo.user.infrastructure.init;

import com.demo.domain.base.user.UserDomainService;
import com.demo.domain.base.user.UserRegistration;
import com.demo.domain.base.user.UserRepository;
import com.demo.domain.base.user.enums.UserType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 演示用管理员初始化，仅 demo.user.init-admin=true 时启用。
 */
@Component
@ConditionalOnProperty(prefix = "demo.user", name = "init-admin", havingValue = "true")
public class AdminUserInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserInitializer.class);

    private static final String ADMIN_NAME = "admin";

    private final UserRepository userRepository;
    private final UserDomainService userDomainService;

    public AdminUserInitializer(UserRepository userRepository, UserDomainService userDomainService) {
        this.userRepository = userRepository;
        this.userDomainService = userDomainService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByName(ADMIN_NAME)) {
            log.info("admin user already exists, skip initialization");
            return;
        }
        UserRegistration registration = UserRegistration.builder()
                .name(ADMIN_NAME)
                .realName("管理员")
                .rawPassword("123456")
                .phone("13800000000")
                .build();
        userRepository.save(userDomainService.create(registration, UserType.ADMIN));
        log.info("initialized admin user: admin / 123456");
    }
}
