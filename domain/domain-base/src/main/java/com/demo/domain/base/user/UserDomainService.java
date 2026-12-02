package com.demo.domain.base.user;

import com.demo.common.core.exception.BizException;
import com.demo.common.core.exception.ForbiddenException;
import com.demo.common.core.exception.UnauthorizedException;
import com.demo.common.core.security.PasswordEncoder;
import com.demo.domain.base.user.enums.UserErrorCode;
import com.demo.domain.base.user.enums.UserStatus;
import com.demo.domain.base.user.enums.UserType;

/**
 * 用户领域服务，承载与用户相关的核心业务规则。
 */
public class UserDomainService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDomainService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User create(UserRegistration registration) {
        return create(registration, UserType.NORMAL);
    }

    public User create(UserRegistration registration, UserType userType) {
        if (userRepository.existsByName(registration.getName())) {
            throw new BizException(UserErrorCode.USERNAME_EXISTS);
        }
        if (userRepository.existsByPhone(registration.getPhone())) {
            throw new BizException(UserErrorCode.PHONE_EXISTS);
        }
        User user = new User();
        user.setName(registration.getName());
        user.setRealName(registration.getRealName());
        user.setPassword(passwordEncoder.encode(registration.getRawPassword()));
        user.setPhone(registration.getPhone());
        user.setUserType(userType.getCode());
        user.setEmail(registration.getEmail());
        user.setOrgId(registration.getOrgId());
        user.setAvatar(registration.getAvatar());
        user.setStatus(UserStatus.NORMAL.getCode());
        return user;
    }

    public void authenticate(User user, String rawPassword) {
        if (user == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new UnauthorizedException(UserErrorCode.INVALID_CREDENTIALS);
        }
        if (UserStatus.DISABLED.getCode().equals(user.getStatus())) {
            throw new ForbiddenException(UserErrorCode.USER_DISABLED);
        }
    }
}
