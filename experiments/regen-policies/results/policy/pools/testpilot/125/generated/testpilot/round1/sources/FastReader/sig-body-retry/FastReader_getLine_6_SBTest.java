package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;
import java.io.BufferedReader;

/**
 * Tests the {@link FastReader#getLine()} method.
 * The test verifies that the line counter starts at 0 before any read,
 * increments after each successful {@code readLine()} call, and does not
 * change after reaching end‑of‑file.
 */
public class FastReader_getLine_6_SBTest {

    @Test
    public void testGetLine() throws Exception {
        // Prepare a multi‑line string with different line terminators.
        String data = "first line\nsecond line\r\nthird line";

        // FastReader requires a Reader, a buffer size and an initial line number.
        FastReader fastReader = new FastReader(new StringReader(data), 8192, 0);
        // Wrap it in a BufferedReader to obtain the convenient readLine() method.
        BufferedReader reader = new BufferedReader(fastReader);

        // Initially no line has been read.
        assertEquals("Line count before any read should be 0", 0, fastReader.getLine());

        // Read first line and verify line count.
        String line1 = reader.readLine();
        assertEquals("first line", line1);
        assertEquals("Line count after first read should be 1", 1, fastReader.getLine());

        // Read second line and verify line count.
        String line2 = reader.readLine();
        assertEquals("second line", line2);
        assertEquals("Line count after second read should be 2", 2, fastReader.getLine());

        // Read third line and verify line count.
        String line3 = reader.readLine();
        assertEquals("third line", line3);
        assertEquals("Line count after third read should be 3", 3, fastReader.getLine());

        // End of input – readLine() returns null and line count stays the same.
        String eof = reader.readLine();
        assertNull("readLine() should return null at EOF", eof);
        assertEquals("Line count after EOF should remain unchanged", 3, fastReader.getLine());
    }
}
