package com.library.controller;

/**
 * Entry point of the controller layer used by the view.
 */
public interface Controller {

    /**
     * Executes a request. Never throws: every failure is converted into an error response.
     */
    Response handle(Request request);
}
