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
        // Input contains two characters, a line‑break, then two more characters.
        String data = "ab\ncd";
        FastReader reader = new FastReader(new StringReader(data));

        // Before any read the column should be at the start position (0).
        assertEquals("Initial column should be 0", 0, reader.getCol());

        // Read first character 'a' – column should advance to 1.
        int ch = reader.read();
        assertEquals('a', ch);
        assertEquals("Column after reading first character", 1, reader.getCol());

        // Read second character 'b' – column should be 2.
        ch = reader.read();
        assertEquals('b', ch);
        assertEquals("Column after reading second character", 2, reader.getCol());

        // Read the newline – column should reset to 0 (start of next line).
        ch = reader.read();
        assertEquals('\n', ch);
        assertEquals("Column after newline should reset to 0", 0, reader.getCol());

        // Read first character of the second line – column should be 1 again.
        ch = reader.read();
        assertEquals('c', ch);
        assertEquals("Column after reading first character of second line", 1, reader.getCol());

        // Read the final character – column should be 2.
        ch = reader.read();
        assertEquals('d', ch);
        assertEquals("Column after reading second character of second line", 2, reader.getCol());

        // End of stream – column should remain unchanged.
        ch = reader.read();
        assertEquals(-1, ch);
        assertEquals("Column after EOF should stay at last value", 2, reader.getCol());
    }
}
