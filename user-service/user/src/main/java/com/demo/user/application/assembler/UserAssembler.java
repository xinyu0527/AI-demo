package com.demo.user.application.assembler;

import com.demo.domain.base.user.User;
import com.demo.user.sdk.dto.UserDTO;

/**
 * 用户领域对象与 DTO 转换。
 */
public final class UserAssembler {

    private UserAssembler() {
    }

    public static UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setRealName(user.getRealName());
        dto.setPhone(user.getPhone());
        dto.setUserType(user.getUserType());
        dto.setEmail(user.getEmail());
        dto.setThirdPartyId(user.getThirdPartyId());
        dto.setOrgId(user.getOrgId());
        dto.setAvatar(user.getAvatar());
        dto.setStatus(user.getStatus());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        return dto;
    }
}
