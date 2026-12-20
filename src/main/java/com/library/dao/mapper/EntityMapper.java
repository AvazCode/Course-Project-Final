package com.library.dao.mapper;

import com.library.entity.BaseEntity;

import java.util.List;

/**
 * Converts an entity to a list of text fields and back.
 *
 * @param <T> entity type
 */
public interface EntityMapper<T extends BaseEntity> {

    List<String> toFields(T entity);

    /**
     * @throws IllegalArgumentException if the fields cannot be converted
     */
    T fromFields(List<String> fields);
}
