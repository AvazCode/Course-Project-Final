package com.library.view;

/**
 * A value the user must enter before a command is executed.
 *
 * @param key    request parameter name
 * @param prompt text shown to the user
 */
public record InputField(String key, String prompt) {
}
