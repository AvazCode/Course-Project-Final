package com.library.service.exception;

/**
 * Thrown when input data does not satisfy validation rules.
 */
public class ValidationException extends ServiceException {

    public ValidationException(String message) {
        super(message);
    }
}
