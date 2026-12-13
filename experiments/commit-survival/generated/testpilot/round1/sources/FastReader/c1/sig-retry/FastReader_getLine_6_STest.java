package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests for {@link FastReader#getLine()}.
 */
public class FastReader_getLine_6_STest {

    @Test
    public void testGetLine() throws Exception {
        // Prepare a string with three logical lines using LF and CRLF line endings.
        String data = "first line\nsecond line\r\nthird line";
        // FastReader's public constructor requires a Reader, a buffer size and the initial line number.
        // Use a reasonable buffer size (e.g., 1024) and start counting from line 1.
        FastReader reader = new FastReader(new StringReader(data), 1024, 1);

        // At construction the line counter should start at 1.
        assertEquals("Initial line number should be 1", 1, reader.getLine());

        // Consume characters up to (and including) the first LF.
        int ch;
        while ((ch = reader.read()) != -1) {
            if (ch == '\n') {
                break;
            }
        }
        // After the first newline the line number must have advanced to 2.
        assertEquals("Line number after first newline should be 2", 2, reader.getLine());

        // Consume characters up to (and including) the CRLF sequence.
        // FastReader treats CR followed by LF as a single line break.
        while ((ch = reader.read()) != -1) {
            if (ch == '\n') {
                break;
            }
        }
        // After the second logical line the line number must be 3.
        assertEquals("Line number after second newline (CRLF) should be 3", 3, reader.getLine());

        // Read the rest of the stream to EOF.
        while ((ch = reader.read()) != -1) {
            // no‑op
        }
        // The line number should remain at the last line after EOF.
        assertEquals("Line number after EOF should remain at 3", 3, reader.getLine());
    }
}
