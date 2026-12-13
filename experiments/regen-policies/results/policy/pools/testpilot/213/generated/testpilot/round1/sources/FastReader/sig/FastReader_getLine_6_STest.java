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
        // Prepare a multi‑line input string.
        String data = "first line\nsecond line\r\nthird line";
        FastReader reader = new FastReader(new StringReader(data));

        // At construction the reader should be positioned at line 1.
        assertEquals("Initial line number should be 1", 1, reader.getLine());

        // Read characters up to (and including) the first newline.
        int ch;
        while ((ch = reader.read()) != -1) {
            if (ch == '\n') {
                break;
            }
        }
        // After consuming the first '\n' the line counter must have advanced to 2.
        assertEquals("Line number after first newline", 2, reader.getLine());

        // Read characters up to (and including) the second newline (which is "\r\n").
        while ((ch = reader.read()) != -1) {
            if (ch == '\n') {
                break;
            }
        }
        // After the Windows‑style newline the line counter must be 3.
        assertEquals("Line number after second newline", 3, reader.getLine());

        // Read the rest of the file; line number should stay at 3 because there is no further newline.
        while ((ch = reader.read()) != -1) {
            // just consume
        }
        assertEquals("Final line number after reading all characters", 3, reader.getLine());
    }
}
