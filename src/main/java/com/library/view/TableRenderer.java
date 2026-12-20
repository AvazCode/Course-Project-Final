package com.library.view;

import java.util.List;

/**
 * Formats tabular data as a plain text table with aligned columns.
 */
public final class TableRenderer {

    private static final int MAX_COLUMN_WIDTH = 40;
    private static final String ELLIPSIS = "...";

    private TableRenderer() {
    }

    public static String render(List<String> headers, List<List<String>> rows) {
        int[] widths = columnWidths(headers, rows);
        StringBuilder out = new StringBuilder();
        String separator = separator(widths);
        out.append(separator).append(line(headers, widths)).append(separator);
        if (rows.isEmpty()) {
            out.append("  (no records)").append(System.lineSeparator());
        }
        for (List<String> row : rows) {
            out.append(line(row, widths));
        }
        if (!rows.isEmpty()) {
            out.append(separator);
        }
        return out.toString();
    }

    private static int[] columnWidths(List<String> headers, List<List<String>> rows) {
        int[] widths = new int[headers.size()];
        for (int i = 0; i < headers.size(); i++) {
            widths[i] = headers.get(i).length();
        }
        for (List<String> row : rows) {
            for (int i = 0; i < widths.length && i < row.size(); i++) {
                widths[i] = Math.max(widths[i], Math.min(MAX_COLUMN_WIDTH, row.get(i).length()));
            }
        }
        return widths;
    }

    private static String line(List<String> cells, int[] widths) {
        StringBuilder line = new StringBuilder("|");
        for (int i = 0; i < widths.length; i++) {
            String cell = i < cells.size() ? fit(cells.get(i), widths[i]) : "";
            line.append(' ').append(String.format("%-" + widths[i] + "s", cell)).append(" |");
        }
        return line.append(System.lineSeparator()).toString();
    }

    private static String fit(String value, int width) {
        if (value.length() <= width) {
            return value;
        }
        return value.substring(0, width - ELLIPSIS.length()) + ELLIPSIS;
    }

    private static String separator(int[] widths) {
        StringBuilder line = new StringBuilder("+");
        for (int width : widths) {
            line.append("-".repeat(width + 2)).append('+');
        }
        return line.append(System.lineSeparator()).toString();
    }
}
