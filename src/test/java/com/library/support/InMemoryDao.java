package com.library.support;

import com.library.dao.DaoException;
import com.library.dao.GenericDao;
import com.library.entity.BaseEntity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Test double that keeps entities in a map. It can be switched to failure mode to simulate storage errors.
 */
public class InMemoryDao<T extends BaseEntity> implements GenericDao<T> {

    private final Map<Long, T> data = new LinkedHashMap<>();
    private final UnaryOperator<T> copier;
    private long sequence;
    private boolean failing;

    public InMemoryDao(UnaryOperator<T> copier) {
        this.copier = copier;
    }

    public void setFailing(boolean failing) {
        this.failing = failing;
    }

    @Override
    public Optional<T> findById(long id) throws DaoException {
        checkFailure();
        return Optional.ofNullable(data.get(id)).map(copier);
    }

    @Override
    public List<T> findAll() throws DaoException {
        return filter(entity -> true);
    }

    @Override
    public T save(T entity) throws DaoException {
        checkFailure();
        if (entity.getId() == 0) {
            entity.setId(++sequence);
        }
        data.put(entity.getId(), copier.apply(entity));
        return entity;
    }

    @Override
    public boolean deleteById(long id) throws DaoException {
        checkFailure();
        return data.remove(id) != null;
    }

    protected List<T> filter(Predicate<T> condition) throws DaoException {
        checkFailure();
        List<T> result = new ArrayList<>();
        for (T entity : data.values()) {
            if (condition.test(entity)) {
                result.add(copier.apply(entity));
            }
        }
        return result;
    }

    private void checkFailure() throws DaoException {
        if (failing) {
            throw new DaoException("simulated storage failure");
        }
    }
}
