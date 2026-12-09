package util;

import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.Test;

/**
 * @author Sai Vardhan Simha Kavuri
 */
public class CsvWriterTest {

    @Test
    public void plainValuesAreNotQuoted() {
        assertEquals("FL-102", CsvWriter.escape("FL-102"));
        assertEquals("42", CsvWriter.escape(42));
        assertEquals("", CsvWriter.escape(null));
    }

    @Test
    public void commasQuotesAndLineBreaksAreQuoted() {
        assertEquals("\"Kingston Rd, Scarborough\"", CsvWriter.escape("Kingston Rd, Scarborough"));
        assertEquals("\"The \"\"big\"\" plow\"", CsvWriter.escape("The \"big\" plow"));
        assertEquals("\"line one\nline two\"", CsvWriter.escape("line one\nline two"));
    }

    @Test
    public void tableUsesCrLfRows() {
        String csv = CsvWriter.toCsv(List.of("Order", "Address"), List.of(List.of(20, "Yonge St, Toronto")));
        assertEquals("Order,Address\r\n20,\"Yonge St, Toronto\"\r\n", csv);
    }

    @Test
    public void fileStartsWithBomAndHoldsTheTable() throws Exception {
        Path f = Files.createTempFile("snowlink", ".csv");
        try {
            CsvWriter.write(f, List.of("Ward", "Reports"), List.of(List.of("Toronto-St. Paul's", 4)));
            String text = Files.readString(f, StandardCharsets.UTF_8);
            assertEquals("﻿Ward,Reports\r\nToronto-St. Paul's,4\r\n", text);
        } finally {
            Files.deleteIfExists(f);
        }
    }
}
