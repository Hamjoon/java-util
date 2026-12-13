package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link FastReader#getCol()}.
 */
public class FastReader_getCol_7_STest {

    @Test
    public void testGetCol() throws Exception {
        // Input contains a newline to verify column reset.
        String input = "ab\nc";
        FastReader reader = new FastReader(new StringReader(input));

        // Before any read the column should be 0.
        assertEquals(0, reader.getCol());

        // Read first character 'a' – column becomes 1.
        reader.read();
        assertEquals(1, reader.getCol());

        // Read second character 'b' – column becomes 2.
        reader.read();
        assertEquals(2, reader.getCol());

        // Read newline – column resets to 0.
        reader.read();
        assertEquals(0, reader.getCol());

        // Read next character 'c' – column becomes 1 again.
        reader.read();
        assertEquals(1, reader.getCol());
    }
}
