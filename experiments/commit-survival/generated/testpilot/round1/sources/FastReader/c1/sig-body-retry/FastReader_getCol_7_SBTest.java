package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests the {@code getCol()} method of {@link FastReader}.
 * The test verifies that the column counter is incremented for each character read
 * and that it is reset when a line‑terminating character is encountered.
 */
public class FastReader_getCol_7_SBTest {

    @Test
    public void testGetCol() throws Exception {
        // Input contains two lines: "ab" and "cd"
        String data = "ab\ncd";

        // FastReader requires a Reader, a buffer size and an initial column offset.
        // Use a reasonable buffer size (e.g., 1024) and start at column 0.
        FastReader reader = new FastReader(new StringReader(data), 1024, 0);

        // No characters have been read yet – column should start at 0
        assertEquals("Initial column", 0, reader.getCol());

        // Read 'a' – column becomes 1
        reader.read();
        assertEquals("After reading first character", 1, reader.getCol());

        // Read 'b' – column becomes 2
        reader.read();
        assertEquals("After reading second character", 2, reader.getCol());

        // Read newline – column resets to 0 (next character will be column 1)
        reader.read();
        assertEquals("After reading newline", 0, reader.getCol());

        // Read 'c' – column becomes 1
        reader.read();
        assertEquals("After reading first character of second line", 1, reader.getCol());

        // Read 'd' – column becomes 2
        reader.read();
        assertEquals("After reading second character of second line", 2, reader.getCol());

        // End of stream – column should remain at the last value (2)
        assertEquals(-1, reader.read()); // consume EOF
        assertEquals("After EOF", 2, reader.getCol());
    }
}
