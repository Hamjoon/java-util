package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FastReader#getLine()}.
 */
public class FastReader_getLine_6_STest {

    @Test
    public void testGetLine() throws Exception {
        // Prepare a multi‑line string with different newline conventions.
        String text = "first line\nsecond line\r\nthird line";
        ByteArrayInputStream in = new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));

        // FastReader does not have a constructor that takes an InputStream directly.
        // It expects a Reader plus buffer size and initial line number.
        // Use an InputStreamReader with UTF‑8 encoding, a reasonable buffer size,
        // and start counting lines from 1.
        FastReader reader = new FastReader(new InputStreamReader(in, StandardCharsets.UTF_8), 8192, 1);

        // At construction the line counter should start at 1 (the first line).
        assertEquals("Line number before any read", 1, reader.getLine());

        // Read characters until the first line‑feed.
        int ch;
        while ((ch = reader.read()) != -1) {
            if (ch == '\n') {
                break;
            }
        }
        // After consuming the first newline the line counter must have advanced to 2.
        assertEquals("Line number after first newline", 2, reader.getLine());

        // Read characters until the second line‑break (CR followed by LF).
        while ((ch = reader.read()) != -1) {
            if (ch == '\r') {
                // Consume the following LF if present.
                reader.mark(1);
                int next = reader.read();
                if (next != '\n') {
                    reader.reset(); // not a CRLF, put the character back.
                }
                break;
            }
        }
        // After the CRLF the line counter must be 3.
        assertEquals("Line number after second newline (CRLF)", 3, reader.getLine());

        // Read the rest of the stream (the third line) to the end.
        while ((ch = reader.read()) != -1) {
            // no‑op
        }
        // No further line breaks were encountered, so the line number stays at 3.
        assertEquals("Line number after reading the whole content", 3, reader.getLine());
    }
}
