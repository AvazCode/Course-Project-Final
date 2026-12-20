package com.library.service.exception;

/**
 * Thrown when an operation is valid syntactically but violates a library rule
 * (for example, no free copies left or the member reached the loan limit).
 */
public class BusinessRuleException extends ServiceException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
