package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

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
        FastReader reader = new FastReader(new StringReader(data));

        // Initially no line has been read.
        assertEquals("Line count before any read should be 0", 0, reader.getLine());

        // Read first line and verify line count.
        String line1 = reader.readLine();
        assertEquals("first line", line1);
        assertEquals("Line count after first read should be 1", 1, reader.getLine());

        // Read second line and verify line count.
        String line2 = reader.readLine();
        assertEquals("second line", line2);
        assertEquals("Line count after second read should be 2", 2, reader.getLine());

        // Read third line and verify line count.
        String line3 = reader.readLine();
        assertEquals("third line", line3);
        assertEquals("Line count after third read should be 3", 3, reader.getLine());

        // End of input – readLine() returns null and line count stays the same.
        String eof = reader.readLine();
        assertNull("readLine() should return null at EOF", eof);
        assertEquals("Line count after EOF should remain unchanged", 3, reader.getLine());
    }
}
