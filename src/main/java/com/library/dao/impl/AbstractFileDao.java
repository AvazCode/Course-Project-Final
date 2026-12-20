package com.library.dao.impl;

import com.library.dao.DaoException;
import com.library.dao.GenericDao;
import com.library.dao.mapper.EntityMapper;
import com.library.entity.BaseEntity;
import com.library.util.CsvUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * File based DAO: entities are kept in memory and written through to a CSV file on every change.
 * Callers always receive copies, so changing a returned object never alters stored data without {@link #save}.
 *
 * @param <T> entity type
 */
public abstract class AbstractFileDao<T extends BaseEntity> implements GenericDao<T> {

    private static final Logger LOGGER = Logger.getLogger(AbstractFileDao.class.getName());
    private static final String COMMENT_PREFIX = "#";

    private final Path file;
    private final EntityMapper<T> mapper;
    private NavigableMap<Long, T> storage;
    private long lastId;

    protected AbstractFileDao(Path file, EntityMapper<T> mapper) {
        this.file = file;
        this.mapper = mapper;
    }

    @Override
    public synchronized Optional<T> findById(long id) throws DaoException {
        return Optional.ofNullable(storage().get(id)).map(this::copy);
    }

    @Override
    public synchronized List<T> findAll() throws DaoException {
        return findBy(entity -> true);
    }

    @Override
    public synchronized T save(T entity) throws DaoException {
        Map<Long, T> data = storage();
        if (entity.getId() == 0) {
            entity.setId(++lastId);
        } else if (!data.containsKey(entity.getId())) {
            throw new DaoException("Cannot update: no record with id " + entity.getId() + " in " + file);
        }
        T previous = data.put(entity.getId(), copy(entity));
        try {
            flush(data);
        } catch (DaoException e) {
            rollback(data, entity.getId(), previous);
            throw e;
        }
        return entity;
    }

    @Override
    public synchronized boolean deleteById(long id) throws DaoException {
        Map<Long, T> data = storage();
        T removed = data.remove(id);
        if (removed == null) {
            return false;
        }
        try {
            flush(data);
        } catch (DaoException e) {
            data.put(id, removed);
            throw e;
        }
        return true;
    }

    /**
     * Returns copies of all entities matching the given condition, ordered by id.
     */
    protected synchronized List<T> findBy(Predicate<T> condition) throws DaoException {
        List<T> result = new ArrayList<>();
        for (T entity : storage().values()) {
            if (condition.test(entity)) {
                result.add(copy(entity));
            }
        }
        return result;
    }

    private void rollback(Map<Long, T> data, long id, T previous) {
        if (previous == null) {
            data.remove(id);
        } else {
            data.put(id, previous);
        }
    }

    private T copy(T entity) {
        return mapper.fromFields(mapper.toFields(entity));
    }

    private NavigableMap<Long, T> storage() throws DaoException {
        if (storage == null) {
            storage = load();
            lastId = storage.isEmpty() ? 0 : storage.lastKey();
        }
        return storage;
    }

    private NavigableMap<Long, T> load() throws DaoException {
        TreeMap<Long, T> data = new TreeMap<>();
        if (Files.notExists(file)) {
            LOGGER.log(Level.INFO, "Data file {0} not found, starting with empty storage", file);
            return data;
        }
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith(COMMENT_PREFIX)) {
                    continue;
                }
                T entity = parse(line, lineNumber);
                data.put(entity.getId(), entity);
            }
        } catch (IOException e) {
            throw new DaoException("Cannot read data file " + file, e);
        }
        return data;
    }

    private T parse(String line, int lineNumber) throws DaoException {
        try {
            return mapper.fromFields(CsvUtil.split(line));
        } catch (RuntimeException e) {
            throw new DaoException("Corrupted record in " + file + " at line " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    private void flush(Map<Long, T> data) throws DaoException {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (T entity : data.values()) {
                    writer.write(CsvUtil.join(mapper.toFields(entity)));
                    writer.newLine();
                }
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DaoException("Cannot write data file " + file, e);
        }
    }
}
