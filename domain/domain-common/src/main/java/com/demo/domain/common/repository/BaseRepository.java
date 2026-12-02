package com.demo.domain.common.repository;

/**
 * 领域仓储基础契约。
 */
public interface BaseRepository<T, ID> {

    T findById(ID id);

    T save(T entity);

    void update(T entity);
}
