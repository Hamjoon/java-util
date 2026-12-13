package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;

public class FastReader_getCol_7_STest {

    @Test
    public void testGetCol() {
        // FastReader expects a Reader and the initial line/column numbers.
        FastReader reader = new FastReader(new StringReader("ab\ncd"), 1, 1);

        // At the very start the column should be 1 (first character position).
        assertEquals("Initial column should be 1", 1, reader.getCol());

        // Read 'a' – column should advance to 2.
        reader.read();
        assertEquals("Column after reading first character", 2, reader.getCol());

        // Read 'b' – column should advance to 3.
        reader.read();
        assertEquals("Column after reading second character", 3, reader.getCol());

        // Read the newline – column should reset to 1 for the next line.
        reader.read();
        assertEquals("Column after newline should reset to 1", 1, reader.getCol());

        // Read 'c' – column should be 2.
        reader.read();
        assertEquals("Column after reading first character of second line", 2, reader.getCol());

        // Read 'd' – column should be 3.
        reader.read();
        assertEquals("Column after reading second character of second line", 3, reader.getCol());
    }
}
