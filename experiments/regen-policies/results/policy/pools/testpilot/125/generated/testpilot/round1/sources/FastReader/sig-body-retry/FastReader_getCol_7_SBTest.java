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
        String data = "ab\ncd";

        // FastReader's constructor requires a Reader, a buffer size and an initial column.
        // Use a reasonable buffer size (e.g., 1024) and start with column 0.
        FastReader reader = new FastReader(new StringReader(data), 1024, 0);

        // No characters read yet – column should be 0.
        assertEquals("Initial column", 0, reader.getCol());

        // Read first character 'a' – column should be 1.
        int ch = reader.read();
        assertEquals('a', ch);
        assertEquals("Column after reading 'a'", 1, reader.getCol());

        // Read second character 'b' – column should be 2.
        ch = reader.read();
        assertEquals('b', ch);
        assertEquals("Column after reading 'b'", 2, reader.getCol());

        // Read newline – column should reset to 0.
        ch = reader.read();
        assertEquals('\n', ch);
        assertEquals("Column after reading newline", 0, reader.getCol());

        // Read next character 'c' – column should be 1 again.
        ch = reader.read();
        assertEquals('c', ch);
        assertEquals("Column after reading 'c' following newline", 1, reader.getCol());

        // Clean up.
        reader.close();
    }
}
