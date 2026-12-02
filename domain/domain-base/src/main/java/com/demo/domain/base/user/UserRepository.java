package com.demo.domain.base.user;

import com.demo.common.core.result.PageResult;
import com.demo.domain.common.repository.BaseRepository;

/**
 * 用户领域仓储。
 */
public interface UserRepository extends BaseRepository<User, Long> {

    User findByName(String name);

    boolean existsByName(String name);

    boolean existsByPhone(String phone);

    PageResult<User> page(int current, int size, String keyword);
}
