package com.demo.user.interfaces.controller;

import com.demo.common.core.result.PageResult;
import com.demo.common.core.result.Result;
import com.demo.user.application.UserApplicationService;
import com.demo.user.sdk.dto.LoginRequest;
import com.demo.user.sdk.dto.LoginResponse;
import com.demo.user.sdk.dto.RegisterRequest;
import com.demo.user.sdk.dto.UserDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 用户接口。
 */
@RestController
@RequestMapping("/v1/users")
public class UserController {

    private final UserApplicationService userApplicationService;

    public UserController(UserApplicationService userApplicationService) {
        this.userApplicationService = userApplicationService;
    }

    @PostMapping("/register")
    public Result<UserDTO> register(@Valid @RequestBody RegisterRequest request) {
        return Result.success(userApplicationService.register(request));
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(userApplicationService.login(request));
    }

    @GetMapping("/me")
    public Result<UserDTO> currentUser() {
        return Result.success(userApplicationService.currentUser());
    }

    @GetMapping
    public Result<PageResult<UserDTO>> page(@RequestParam(defaultValue = "1") long current,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String keyword) {
        return Result.success(userApplicationService.page(current, size, keyword));
    }

    @GetMapping("/{id}")
    public Result<UserDTO> getById(@PathVariable Long id) {
        return Result.success(userApplicationService.getById(id));
    }
}
