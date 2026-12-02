package com.demo.user.sdk.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 用户注册请求。
 */
@Data
public class RegisterRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "名称不能为空")
    @Size(min = 2, max = 32, message = "名称长度需在 2-32 之间")
    private String name;

    @NotBlank(message = "真实名称不能为空")
    @Size(max = 32, message = "真实名称长度不能超过 32")
    private String realName;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需在 6-32 之间")
    private String password;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @Size(max = 128, message = "邮箱长度不能超过 128")
    private String email;

    private Long orgId;

    @Size(max = 255, message = "头像地址长度不能超过 255")
    private String avatar;
}
