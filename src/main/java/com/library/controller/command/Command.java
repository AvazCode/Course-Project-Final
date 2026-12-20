package com.library.controller.command;

import com.library.controller.Response;
import com.library.service.exception.ServiceException;

import java.util.Map;

/**
 * A single user action.
 */
@FunctionalInterface
public interface Command {

    Response execute(Map<String, String> parameters) throws InvalidParameterException, ServiceException;
}
