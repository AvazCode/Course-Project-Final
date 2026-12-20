package com.library.service.exception;

/**
 * Thrown when a requested entity does not exist.
 */
public class EntityNotFoundException extends ServiceException {

    public EntityNotFoundException(String entityName, long id) {
        super(entityName + " with id " + id + " was not found");
    }
}
