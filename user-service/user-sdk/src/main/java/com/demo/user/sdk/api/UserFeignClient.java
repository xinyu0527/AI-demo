package com.demo.user.sdk.api;

import com.demo.common.core.result.PageResult;
import com.demo.common.core.result.Result;
import com.demo.user.sdk.dto.LoginRequest;
import com.demo.user.sdk.dto.LoginResponse;
import com.demo.user.sdk.dto.RegisterRequest;
import com.demo.user.sdk.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * user 服务 Feign 契约。
 *
 * <p>消费方需引入 spring-cloud-starter-openfeign 并开启
 * @EnableFeignClients(basePackages = "com.demo.user.sdk")。</p>
 */
@FeignClient(name = "user-service", path = "/v1/users")
public interface UserFeignClient {

    @PostMapping("/register")
    Result<UserDTO> register(@RequestBody RegisterRequest request);

    @PostMapping("/login")
    Result<LoginResponse> login(@RequestBody LoginRequest request);

    @GetMapping("/me")
    Result<UserDTO> currentUser();

    @GetMapping("/{id}")
    Result<UserDTO> getById(@PathVariable("id") Long id);

    @GetMapping
    Result<PageResult<UserDTO>> page(@RequestParam("current") long current,
                                     @RequestParam("size") long size,
                                     @RequestParam(value = "keyword", required = false) String keyword);
}
