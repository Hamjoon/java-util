package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

/**
 * Tests for {@link FastReader#getCol()}.
 */
public class FastReader_getCol_7_STest {

    @Test
    public void testGetCol() throws IOException {
        // Input contains two characters, a newline, then two more characters.
        String data = "ab\ncd";

        // FastReader's constructor requires a Reader, a buffer size and an initial column offset.
        // The buffer size can be any reasonable positive value; 1024 is a common default.
        // The initial column offset is set to 0 because we start at the beginning of the stream.
        FastReader reader = new FastReader(new StringReader(data), 1024, 0);

        // Before any read the column is expected to be 0 (no characters consumed yet).
        assertEquals("Initial column should be 0", 0, reader.getCol());

        // Read 'a' – column should advance to 1.
        int ch = reader.read();
        assertEquals('a', ch);
        assertEquals("Column after reading 'a'", 1, reader.getCol());

        // Read 'b' – column should advance to 2.
        ch = reader.read();
        assertEquals('b', ch);
        assertEquals("Column after reading 'b'", 2, reader.getCol());

        // Read newline – column should reset to 0.
        ch = reader.read();
        assertEquals('\n', ch);
        assertEquals("Column after reading newline", 0, reader.getCol());

        // Read 'c' – column should be 1 again (first character on new line).
        ch = reader.read();
        assertEquals('c', ch);
        assertEquals("Column after reading 'c' on new line", 1, reader.getCol());

        // Read 'd' – column should be 2.
        ch = reader.read();
        assertEquals('d', ch);
        assertEquals("Column after reading 'd'", 2, reader.getCol());

        // End of stream – column should stay at the last value (2) and not change.
        ch = reader.read();
        assertEquals(-1, ch);
        assertEquals("Column after EOF", 2, reader.getCol());
    }
}
