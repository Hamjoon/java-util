package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests for {@link FastReader#getCol()}.
 */
public class FastReader_getCol_7_SBTest {

    @Test
    public void testGetCol() throws Exception {
        // Input contains a newline to verify column reset.
        String input = "ab\ncd";
        // FastReader requires a buffer size and a tab size; use typical defaults.
        FastReader reader = new FastReader(new StringReader(input), 1024, 8);

        // Before any read the column should be 0.
        assertEquals("Initial column", 0, reader.getCol());

        // Read first character 'a' – column becomes 1.
        assertEquals('a', reader.read());
        assertEquals("After reading 'a'", 1, reader.getCol());

        // Read second character 'b' – column becomes 2.
        assertEquals('b', reader.read());
        assertEquals("After reading 'b'", 2, reader.getCol());

        // Read newline – column resets to 0.
        assertEquals('\n', reader.read());
        assertEquals("After reading newline", 0, reader.getCol());

        // Read character after newline – column starts again at 1.
        assertEquals('c', reader.read());
        assertEquals("After reading 'c' post‑newline", 1, reader.getCol());

        // Clean up.
        reader.close();
    }
}
