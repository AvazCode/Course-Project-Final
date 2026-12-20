package com.library.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Minimal RFC-4180 style helper for writing and parsing a single CSV line.
 * Values containing commas, quotes or line breaks are quoted; quotes are doubled.
 */
public final class CsvUtil {

    private static final char SEPARATOR = ',';
    private static final char QUOTE = '"';

    private CsvUtil() {
    }

    public static String join(List<String> values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                line.append(SEPARATOR);
            }
            line.append(escape(values.get(i)));
        }
        return line.toString();
    }

    public static List<String> split(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == QUOTE && i + 1 < line.length() && line.charAt(i + 1) == QUOTE) {
                    current.append(QUOTE);
                    i++;
                } else if (c == QUOTE) {
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else if (c == QUOTE) {
                inQuotes = true;
            } else if (c == SEPARATOR) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        values.add(current.toString());
        return values;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace('\n', ' ').replace('\r', ' ');
        boolean needsQuotes = sanitized.indexOf(SEPARATOR) >= 0 || sanitized.indexOf(QUOTE) >= 0;
        if (!needsQuotes) {
            return sanitized;
        }
        return QUOTE + sanitized.replace("\"", "\"\"") + QUOTE;
    }
}
