package com.library.view;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class TableRendererTest {

    @Test
    void columnsAreAlignedToWidestValue() {
        String table = TableRenderer.render(List.of("ID", "Title"),
                List.of(List.of("1", "Dune"), List.of("22", "It")));
        assertTrue(table.contains("| ID | Title |"));
        assertTrue(table.contains("| 1  | Dune  |"));
        assertTrue(table.contains("| 22 | It    |"));
    }

    @Test
    void longValuesAreShortened() {
        String table = TableRenderer.render(List.of("Title"), List.of(List.of("x".repeat(60))));
        assertTrue(table.contains("x".repeat(37) + "..."));
    }

    @Test
    void emptyTableShowsPlaceholder() {
        assertTrue(TableRenderer.render(List.of("ID"), List.of()).contains("(no records)"));
    }
}
