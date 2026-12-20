package com.library.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvUtilTest {

    @Test
    void simpleValuesAreJoinedWithCommas() {
        assertEquals("1,abc,", CsvUtil.join(java.util.Arrays.asList("1", "abc", null)));
    }

    @Test
    void valuesWithSpecialCharactersSurviveRoundTrip() {
        List<String> values = List.of("1", "Hello, world", "He said \"hi\"", "");
        assertEquals(values, CsvUtil.split(CsvUtil.join(values)));
    }

    @Test
    void lineBreaksAreReplacedWithSpaces() {
        assertEquals(List.of("a b"), CsvUtil.split(CsvUtil.join(List.of("a\nb"))));
    }
}
