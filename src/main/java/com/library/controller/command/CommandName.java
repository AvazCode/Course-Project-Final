package com.library.controller.command;

import java.util.Arrays;
import java.util.Optional;

public enum CommandName {
    LIST_BOOKS,
    LIST_AVAILABLE_BOOKS,
    SEARCH_BOOKS,
    ADD_BOOK,
    UPDATE_BOOK,
    ADD_COPIES,
    REMOVE_BOOK,
    LIST_MEMBERS,
    REGISTER_MEMBER,
    SEARCH_MEMBERS,
    UPDATE_MEMBER,
    DEACTIVATE_MEMBER,
    ISSUE_BOOK,
    RETURN_BOOK,
    EXTEND_LOAN,
    LIST_ACTIVE_LOANS,
    LIST_OVERDUE_LOANS,
    MEMBER_LOANS,
    STATISTICS,
    POPULAR_BOOKS;

    public static Optional<CommandName> fromString(String value) {
        if (value == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(name -> name.name().equalsIgnoreCase(value.trim()))
                .findFirst();
    }
}
