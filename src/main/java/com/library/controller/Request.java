package com.library.controller;

import java.util.Map;

/**
 * A user request coming from the view: a command name and named text parameters.
 */
public record Request(String command, Map<String, String> parameters) {

    public Request {
        parameters = parameters == null ? Map.of() : Map.copyOf(parameters);
    }

    public static Request of(String command) {
        return new Request(command, Map.of());
    }
}
