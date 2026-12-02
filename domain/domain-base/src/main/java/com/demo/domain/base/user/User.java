package com.demo.domain.base.user;

import com.baomidou.mybatisplus.annotation.TableName;
import com.demo.domain.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户领域实体（对应 biz_user 表）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("biz_user")
public class User extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 登录名称。
     */
    private String name;

    /**
     * 真实名称。
     */
    private String realName;

    /**
     * BCrypt 加密后的密码。
     */
    private String password;

    /**
     * 手机号。
     */
    private String phone;

    /**
     * 用户类型，见 UserType。
     */
    private Integer userType;

    /**
     * 邮箱。
     */
    private String email;

    /**
     * 第三方平台标识。
     */
    private String thirdPartyId;

    /**
     * 组织 ID。
     */
    private Long orgId;

    /**
     * 头像地址。
     */
    private String avatar;

    /**
     * 状态，见 UserStatus。
     */
    private Integer status;
}
