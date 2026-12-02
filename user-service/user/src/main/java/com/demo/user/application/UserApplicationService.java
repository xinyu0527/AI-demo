package com.demo.user.application;

import com.demo.common.auth.context.LoginUser;
import com.demo.common.auth.context.UserContext;
import com.demo.common.auth.jwt.JwtTokenService;
import com.demo.common.core.exception.BizException;
import com.demo.common.core.exception.NotFoundException;
import com.demo.common.core.result.PageResult;
import com.demo.domain.base.user.User;
import com.demo.domain.base.user.UserDomainService;
import com.demo.domain.base.user.UserRegistration;
import com.demo.domain.base.user.UserRepository;
import com.demo.domain.base.user.enums.UserErrorCode;
import com.demo.user.application.assembler.UserAssembler;
import com.demo.user.sdk.dto.LoginRequest;
import com.demo.user.sdk.dto.LoginResponse;
import com.demo.user.sdk.dto.RegisterRequest;
import com.demo.user.sdk.dto.UserDTO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户应用服务：编排领域对象，处理用例。
 */
@Service
public class UserApplicationService {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserRepository userRepository;
    private final UserDomainService userDomainService;
    private final JwtTokenService jwtTokenService;

    public UserApplicationService(UserRepository userRepository,
                                  UserDomainService userDomainService,
                                  JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.userDomainService = userDomainService;
        this.jwtTokenService = jwtTokenService;
    }

    @Transactional
    public UserDTO register(RegisterRequest request) {
        UserRegistration registration = UserRegistration.builder()
                .name(request.getName())
                .realName(request.getRealName())
                .rawPassword(request.getPassword())
                .phone(request.getPhone())
                .email(request.getEmail())
                .orgId(request.getOrgId())
                .avatar(request.getAvatar())
                .build();
        try {
            User user = userDomainService.create(registration);
            return UserAssembler.toDTO(userRepository.save(user));
        } catch (DuplicateKeyException ex) {
            // 并发场景下由数据库唯一键兜底，按实际冲突字段返回对应业务码
            if (userRepository.existsByName(request.getName())) {
                throw new BizException(UserErrorCode.USERNAME_EXISTS);
            }
            throw new BizException(UserErrorCode.PHONE_EXISTS);
        }
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByName(request.getName());
        userDomainService.authenticate(user, request.getPassword());
        LoginUser loginUser = new LoginUser(user.getId(), user.getName(), user.getRealName());
        LoginResponse response = new LoginResponse();
        response.setToken(jwtTokenService.createToken(loginUser));
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtTokenService.getExpireSeconds());
        response.setUser(UserAssembler.toDTO(user));
        return response;
    }

    public UserDTO currentUser() {
        return getById(UserContext.required().getUserId());
    }

    public UserDTO getById(Long id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new NotFoundException(UserErrorCode.USER_NOT_FOUND);
        }
        return UserAssembler.toDTO(user);
    }

    public PageResult<UserDTO> page(long current, long size, String keyword) {
        int safeSize = size <= 0 ? 10 : (int) Math.min(size, MAX_PAGE_SIZE);
        int safeCurrent = current <= 0 ? 1 : (int) current;
        PageResult<User> page = userRepository.page(safeCurrent, safeSize, keyword);
        List<UserDTO> records = page.getRecords().stream()
                .map(UserAssembler::toDTO)
                .collect(Collectors.toList());
        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize(), page.getPages());
    }
}
