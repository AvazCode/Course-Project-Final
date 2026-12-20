package com.library.controller.command;

/**
 * Thrown when a request parameter is missing or cannot be converted to the required type.
 */
public class InvalidParameterException extends Exception {

    public InvalidParameterException(String message) {
        super(message);
    }
}
