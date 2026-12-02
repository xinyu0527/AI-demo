package com.demo.domain.base.user.enums;

import com.demo.domain.common.enums.BaseEnum;

/**
 * 用户类型。
 */
public enum UserType implements BaseEnum {

    ADMIN(1, "管理员"),
    NORMAL(2, "普通用户");

    private final Integer code;
    private final String desc;

    UserType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getDesc() {
        return desc;
    }

    public static UserType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (UserType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }
}
