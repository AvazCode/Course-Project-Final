package com.library.controller.command;

import com.library.entity.Genre;

import java.util.Arrays;
import java.util.Map;

/**
 * Typed access to text request parameters.
 */
public final class Parameters {

    public static final String ID = "id";
    public static final String ISBN = "isbn";
    public static final String TITLE = "title";
    public static final String AUTHOR = "author";
    public static final String YEAR = "year";
    public static final String GENRE = "genre";
    public static final String COPIES = "copies";
    public static final String KEYWORD = "keyword";
    public static final String NAME = "name";
    public static final String EMAIL = "email";
    public static final String PHONE = "phone";
    public static final String BOOK_ID = "bookId";
    public static final String MEMBER_ID = "memberId";
    public static final String LOAN_ID = "loanId";
    public static final String LIMIT = "limit";

    private Parameters() {
    }

    public static String getString(Map<String, String> parameters, String key) throws InvalidParameterException {
        String value = parameters.get(key);
        if (value == null || value.isBlank()) {
            throw new InvalidParameterException("parameter '" + key + "' is required");
        }
        return value.trim();
    }

    public static long getLong(Map<String, String> parameters, String key) throws InvalidParameterException {
        String value = getString(parameters, key);
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new InvalidParameterException("'" + value + "' is not a valid number for '" + key + "'");
        }
    }

    public static int getInt(Map<String, String> parameters, String key) throws InvalidParameterException {
        String value = getString(parameters, key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new InvalidParameterException("'" + value + "' is not a valid number for '" + key + "'");
        }
    }

    public static Genre getGenre(Map<String, String> parameters, String key) throws InvalidParameterException {
        String value = getString(parameters, key);
        return Genre.fromName(value).orElseThrow(() -> new InvalidParameterException(
                "unknown genre '" + value + "', expected one of " + Arrays.toString(Genre.values())));
    }
}
