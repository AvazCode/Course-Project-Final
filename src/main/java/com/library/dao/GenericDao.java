package com.library.dao;

import com.library.entity.BaseEntity;

import java.util.List;
import java.util.Optional;

/**
 * Basic CRUD contract shared by all DAOs.
 *
 * @param <T> entity type
 */
public interface GenericDao<T extends BaseEntity> {

    Optional<T> findById(long id) throws DaoException;

    List<T> findAll() throws DaoException;

    /**
     * Inserts the entity when its id is 0 (a new id is generated), otherwise updates it.
     *
     * @param entity entity to store
     * @return the stored entity with its id set
     */
    T save(T entity) throws DaoException;

    boolean deleteById(long id) throws DaoException;
}
