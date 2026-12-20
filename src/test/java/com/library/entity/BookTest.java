package com.library.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookTest {

    @Test
    void availabilityDependsOnFreeCopies() {
        Book book = new Book(1, "1234567890", "T", "A", 2000, Genre.OTHER, 3, 1);
        assertTrue(book.isAvailable());
        assertEquals(2, book.getBorrowedCopies());
        book.setAvailableCopies(0);
        assertFalse(book.isAvailable());
    }

    @Test
    void entitiesAreEqualById() {
        Book first = new Book(7, "1234567890", "First", "A", 2000, Genre.OTHER, 1, 1);
        Book second = new Book(7, "0987654321", "Second", "B", 2001, Genre.FICTION, 2, 2);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, new Book(8, "1234567890", "First", "A", 2000, Genre.OTHER, 1, 1));
    }

    @Test
    void genreLookupIsCaseInsensitive() {
        assertEquals(Genre.SCIENCE, Genre.fromName(" science ").orElseThrow());
        assertTrue(Genre.fromName("poetry").isEmpty());
        assertTrue(Genre.fromName(null).isEmpty());
    }
}
