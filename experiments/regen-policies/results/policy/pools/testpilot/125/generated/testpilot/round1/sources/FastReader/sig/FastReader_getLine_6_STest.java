package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests for {@link FastReader#getLine()}.
 */
public class FastReader_getLine_6_STest {

    @Test
    public void testGetLine() throws Exception {
        // Input with three logical lines separated by '\n'
        String data = "line1\nline2\nline3";
        FastReader reader = new FastReader(new StringReader(data));

        // At construction the reader is positioned at the first character of line 1
        assertEquals("Initial line should be 1", 1, reader.getLine());

        // Consume the characters of the first line ("line1")
        for (int i = 0; i < "line1".length(); i++) {
            reader.getCharAndAdvance();
        }
        // Still on line 1 because we have not yet consumed the newline
        assertEquals("After reading first line characters, line should still be 1", 1, reader.getLine());

        // Consume the newline character that ends the first line
        reader.getCharAndAdvance();
        // The line number should now have advanced to 2
        assertEquals("After consuming first newline, line should be 2", 2, reader.getLine());

        // Consume the characters of the second line ("line2")
        for (int i = 0; i < "line2".length(); i++) {
            reader.getCharAndAdvance();
        }
        // Still on line 2
        assertEquals("After reading second line characters, line should still be 2", 2, reader.getLine());

        // Consume the newline that ends the second line
        reader.getCharAndAdvance();
        // The line number should now be 3
        assertEquals("After consuming second newline, line should be 3", 3, reader.getLine());

        // Consume the characters of the third line ("line3")
        for (int i = 0; i < "line3".length(); i++) {
            reader.getCharAndAdvance();
        }
        // No further newline, so line should remain 3
        assertEquals("After reading final line characters, line should still be 3", 3, reader.getLine());

        // Attempt to read past EOF; getCharAndAdvance returns -1 and line should stay unchanged
        int eof = reader.getCharAndAdvance();
        assertEquals("EOF should be indicated by -1", -1, eof);
        assertEquals("Line number after EOF should remain 3", 3, reader.getLine());
    }
}
