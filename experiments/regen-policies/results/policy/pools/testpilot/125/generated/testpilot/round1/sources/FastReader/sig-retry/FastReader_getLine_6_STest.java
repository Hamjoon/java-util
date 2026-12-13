package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests for {@link FastReader#getLine()}.
 */
public class FastReader_getLine_6_STest {

    /**
     * Helper that reads a single character from the {@link FastReader}
     * and returns the int value (or -1 at EOF). This mirrors the
     * behaviour of {@code FastReader#getCharAndAdvance()} in earlier
     * versions of the library.
     */
    private static int readChar(FastReader fr) {
        // FastReader implements the standard {@code read()} contract:
        // it returns the next character and advances the internal pointer,
        // or -1 if the end of the stream has been reached.
        return fr.read();
    }

    @Test
    public void testGetLine() throws Exception {
        // Input with three logical lines separated by '\n'
        String data = "line1\nline2\nline3";

        // FastReader's public constructor requires a Reader, a buffer size,
        // and the initial line number.  We use a reasonable buffer size (e.g. 1024)
        // and start counting lines from 1.
        FastReader reader = new FastReader(new StringReader(data), 1024, 1);

        // At construction the reader is positioned at the first character of line 1
        assertEquals("Initial line should be 1", 1, reader.getLine());

        // Consume the characters of the first line ("line1")
        for (int i = 0; i < "line1".length(); i++) {
            readChar(reader);
        }
        // Still on line 1 because we have not yet consumed the newline
        assertEquals("After reading first line characters, line should still be 1", 1, reader.getLine());

        // Consume the newline character that ends the first line
        readChar(reader);
        // The line number should now have advanced to 2
        assertEquals("After consuming first newline, line should be 2", 2, reader.getLine());

        // Consume the characters of the second line ("line2")
        for (int i = 0; i < "line2".length(); i++) {
            readChar(reader);
        }
        // Still on line 2
        assertEquals("After reading second line characters, line should still be 2", 2, reader.getLine());

        // Consume the newline that ends the second line
        readChar(reader);
        // The line number should now be 3
        assertEquals("After consuming second newline, line should be 3", 3, reader.getLine());

        // Consume the characters of the third line ("line3")
        for (int i = 0; i < "line3".length(); i++) {
            readChar(reader);
        }
        // No further newline, so line should remain 3
        assertEquals("After reading final line characters, line should still be 3", 3, reader.getLine());

        // Attempt to read past EOF; read() returns -1 and line should stay unchanged
        int eof = readChar(reader);
        assertEquals("EOF should be indicated by -1", -1, eof);
        assertEquals("Line number after EOF should remain 3", 3, reader.getLine());
    }
}
