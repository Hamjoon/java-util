package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests the {@link FastReader#getLine()} method.
 */
public class FastReader_getLine_6_SBTest {

    @Test
    public void testGetLine() throws Exception {
        // Prepare a multi‑line input source.
        String data = "first line\nsecond line\nthird line";
        FastReader reader = new FastReader(new StringReader(data));

        // Before any read operation the line counter should be 0.
        assertEquals("Line counter before reading any data", 0, reader.getLine());

        // Read the first line and verify the line counter increments to 1.
        String line1 = reader.readLine();
        assertEquals("first line", line1);
        assertEquals("Line counter after first read", 1, reader.getLine());

        // Read the second line and verify the line counter increments to 2.
        String line2 = reader.readLine();
        assertEquals("second line", line2);
        assertEquals("Line counter after second read", 2, reader.getLine());

        // Read the third line and verify the line counter increments to 3.
        String line3 = reader.readLine();
        assertEquals("third line", line3);
        assertEquals("Line counter after third read", 3, reader.getLine());

        // After EOF the line counter should stay at the last line number.
        assertNull("No more lines should be available", reader.readLine());
        assertEquals("Line counter after EOF", 3, reader.getLine());
    }
}
