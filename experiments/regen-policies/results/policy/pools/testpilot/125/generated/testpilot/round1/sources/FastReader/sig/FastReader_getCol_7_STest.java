package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastReader_getCol_7_STest {

    @Test
    public void testGetCol() {
        // Prepare a string that contains a newline so we can verify column reset.
        FastReader reader = new FastReader("ab\ncd");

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
