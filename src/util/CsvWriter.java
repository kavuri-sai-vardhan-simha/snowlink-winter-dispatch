package util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Writes tables as CSV files (RFC 4180): fields that contain a comma,
 * quote or line break are quoted, and quotes inside them are doubled.
 * Files are UTF-8 with a byte-order mark so Excel shows accents correctly.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class CsvWriter {

    private static final String LINE_END = "\r\n";

    private CsvWriter() {
    }

    /**
     * @param value a cell value (null becomes an empty field)
     * @return the value as one CSV field
     */
    public static String escape(Object value) {
        if (value == null) {
            return "";
        }
        String s = value.toString();
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    /**
     * @param header the column names
     * @param rows   the data rows
     * @return the whole table as CSV text
     */
    public static String toCsv(List<String> header, List<? extends List<?>> rows) {
        StringBuilder sb = new StringBuilder();
        appendRow(sb, header);
        for (List<?> row : rows) {
            appendRow(sb, row);
        }
        return sb.toString();
    }

    /**
     * Writes the table to a file, replacing it if it exists.
     *
     * @param file   the target file
     * @param header the column names
     * @param rows   the data rows
     * @throws IOException if the file cannot be written
     */
    public static void write(Path file, List<String> header, List<? extends List<?>> rows) throws IOException {
        Files.writeString(file, "﻿" + toCsv(header, rows), StandardCharsets.UTF_8);
    }

    private static void appendRow(StringBuilder sb, List<?> row) {
        for (int i = 0; i < row.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(row.get(i)));
        }
        sb.append(LINE_END);
    }
}
