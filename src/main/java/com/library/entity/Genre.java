package com.library.entity;

import java.util.Arrays;
import java.util.Optional;

/**
 * Book genres supported by the library.
 */
public enum Genre {
    FICTION,
    SCIENCE,
    HISTORY,
    TECHNOLOGY,
    CHILDREN,
    OTHER;

    /**
     * Case-insensitive lookup of a genre by its name.
     *
     * @param name genre name entered by the user
     * @return the matching genre, or empty if nothing matches
     */
    public static Optional<Genre> fromName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        String normalized = name.trim();
        return Arrays.stream(values())
                .filter(genre -> genre.name().equalsIgnoreCase(normalized))
                .findFirst();
    }
}
