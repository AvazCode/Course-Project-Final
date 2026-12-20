package com.library.controller;

import java.util.List;

/**
 * Result of a command prepared for display: a message and an optional table.
 * The view only works with text, so it never depends on entity classes.
 */
public final class Response {

    private final boolean success;
    private final String message;
    private final List<String> headers;
    private final List<List<String>> rows;

    private Response(boolean success, String message, List<String> headers, List<List<String>> rows) {
        this.success = success;
        this.message = message;
        this.headers = List.copyOf(headers);
        this.rows = rows.stream().map(List::copyOf).toList();
    }

    public static Response success(String message) {
        return new Response(true, message, List.of(), List.of());
    }

    public static Response table(String message, List<String> headers, List<List<String>> rows) {
        return new Response(true, message, headers, rows);
    }

    public static Response error(String message) {
        return new Response(false, message, List.of(), List.of());
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<String> getHeaders() {
        return headers;
    }

    public List<List<String>> getRows() {
        return rows;
    }

    public boolean hasTable() {
        return !headers.isEmpty();
    }
}
