package com.library.entity;

import java.util.Objects;

/**
 * Common super class for all persistent entities. Every entity is identified by a numeric id.
 */
public abstract class BaseEntity {

    private long id;

    protected BaseEntity() {
    }

    protected BaseEntity(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return id == ((BaseEntity) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }
}
