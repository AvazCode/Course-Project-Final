package com.library.controller;

import com.library.controller.command.InvalidParameterException;
import com.library.controller.command.Parameters;
import com.library.entity.Genre;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParametersTest {

    @Test
    void valuesAreConverted() throws InvalidParameterException {
        Map<String, String> p = Map.of("n", "42", "g", "fiction", "s", "  text ");
        assertEquals(42, Parameters.getInt(p, "n"));
        assertEquals(42L, Parameters.getLong(p, "n"));
        assertEquals(Genre.FICTION, Parameters.getGenre(p, "g"));
        assertEquals("text", Parameters.getString(p, "s"));
    }

    @Test
    void missingOrInvalidValuesAreRejected() {
        Map<String, String> p = Map.of("n", "forty", "g", "poetry", "blank", " ");
        assertThrows(InvalidParameterException.class, () -> Parameters.getString(p, "absent"));
        assertThrows(InvalidParameterException.class, () -> Parameters.getString(p, "blank"));
        assertThrows(InvalidParameterException.class, () -> Parameters.getInt(p, "n"));
        assertThrows(InvalidParameterException.class, () -> Parameters.getLong(p, "n"));
        assertThrows(InvalidParameterException.class, () -> Parameters.getGenre(p, "g"));
    }
}
