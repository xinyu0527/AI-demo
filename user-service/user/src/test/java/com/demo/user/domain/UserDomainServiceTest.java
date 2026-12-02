package com.demo.user.domain;

import com.demo.common.core.exception.BizException;
import com.demo.common.core.exception.ForbiddenException;
import com.demo.common.core.exception.UnauthorizedException;
import com.demo.common.core.security.PasswordEncoder;
import com.demo.domain.base.user.User;
import com.demo.domain.base.user.UserDomainService;
import com.demo.domain.base.user.UserRegistration;
import com.demo.domain.base.user.UserRepository;
import com.demo.domain.base.user.enums.UserErrorCode;
import com.demo.domain.base.user.enums.UserStatus;
import com.demo.domain.base.user.enums.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.Mockito.when;

/**
 * 用户领域服务单元测试。
 */
@ExtendWith(MockitoExtension.class)
class UserDomainServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserDomainService userDomainService;

    @BeforeEach
    void setUp() {
        userDomainService = new UserDomainService(userRepository, passwordEncoder);
    }

    private UserRegistration registration() {
        return UserRegistration.builder()
                .name("tom")
                .realName("汤姆")
                .rawPassword("123456")
                .phone("13800000001")
                .build();
    }

    @Test
    void should_encode_password_and_fill_defaults() {
        when(userRepository.existsByName("tom")).thenReturn(false);
        when(userRepository.existsByPhone("13800000001")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("$2a$10$encoded");

        User user = userDomainService.create(registration());

        assertThat(user.getPassword()).isEqualTo("$2a$10$encoded");
        assertThat(user.getStatus()).isEqualTo(UserStatus.NORMAL.getCode());
        assertThat(user.getUserType()).isEqualTo(UserType.NORMAL.getCode());
        assertThat(user.getName()).isEqualTo("tom");
    }

    @Test
    void should_reject_duplicate_name() {
        when(userRepository.existsByName("tom")).thenReturn(true);

        BizException exception = catchThrowableOfType(() -> userDomainService.create(registration()),
                BizException.class);

        assertThat(exception).isNotNull();
        assertThat(exception.getCode()).isEqualTo(UserErrorCode.USERNAME_EXISTS.getCode());
    }

    @Test
    void should_reject_duplicate_phone() {
        when(userRepository.existsByName("tom")).thenReturn(false);
        when(userRepository.existsByPhone("13800000001")).thenReturn(true);

        BizException exception = catchThrowableOfType(() -> userDomainService.create(registration()),
                BizException.class);

        assertThat(exception).isNotNull();
        assertThat(exception.getCode()).isEqualTo(UserErrorCode.PHONE_EXISTS.getCode());
    }

    @Test
    void should_reject_wrong_password() {
        User user = new User();
        user.setPassword("$2a$10$encoded");
        user.setStatus(UserStatus.NORMAL.getCode());
        when(passwordEncoder.matches("bad", "$2a$10$encoded")).thenReturn(false);

        UnauthorizedException exception = catchThrowableOfType(
                () -> userDomainService.authenticate(user, "bad"), UnauthorizedException.class);

        assertThat(exception).isNotNull();
        assertThat(exception.getCode()).isEqualTo(UserErrorCode.INVALID_CREDENTIALS.getCode());
    }

    @Test
    void should_reject_disabled_user() {
        User user = new User();
        user.setPassword("$2a$10$encoded");
        user.setStatus(UserStatus.DISABLED.getCode());
        when(passwordEncoder.matches("123456", "$2a$10$encoded")).thenReturn(true);

        ForbiddenException exception = catchThrowableOfType(
                () -> userDomainService.authenticate(user, "123456"), ForbiddenException.class);

        assertThat(exception).isNotNull();
        assertThat(exception.getCode()).isEqualTo(UserErrorCode.USER_DISABLED.getCode());
    }
}
