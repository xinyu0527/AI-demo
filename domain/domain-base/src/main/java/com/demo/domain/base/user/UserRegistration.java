package com.demo.domain.base.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户注册值对象，隔离接口 DTO 与领域模型。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistration implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String realName;
    private String rawPassword;
    private String phone;
    private String email;
    private Long orgId;
    private String avatar;
}
