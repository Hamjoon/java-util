package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;

/**
 * Tests for {@link FastReader#getCol()}.
 */
public class FastReader_getCol_7_STest {

    @Test
    public void testGetCol() throws Exception {
        // Input contains two characters, a newline, then another character.
        String input = "ab\nc";
        FastReader reader = new FastReader(new StringReader(input));

        // Initially the column should be 0 (no characters have been read yet).
        assertEquals("Initial column should be 0", 0, reader.getCol());

        // Read first character 'a' – column should advance to 1.
        int ch = reader.read();
        assertEquals('a', ch);
        assertEquals("Column after reading 'a' should be 1", 1, reader.getCol());

        // Read second character 'b' – column should advance to 2.
        ch = reader.read();
        assertEquals('b', ch);
        assertEquals("Column after reading 'b' should be 2", 2, reader.getCol());

        // Read newline – column should reset to 0 (start of next line).
        ch = reader.read();
        assertEquals('\n', ch);
        assertEquals("Column after reading newline should reset to 0", 0, reader.getCol());

        // Read character 'c' on the new line – column should be 1.
        ch = reader.read();
        assertEquals('c', ch);
        assertEquals("Column after reading 'c' should be 1", 1, reader.getCol());

        // End of stream – column should remain unchanged (still 1).
        ch = reader.read();
        assertEquals(-1, ch);
        assertEquals("Column after EOF should remain unchanged", 1, reader.getCol());
    }
}
