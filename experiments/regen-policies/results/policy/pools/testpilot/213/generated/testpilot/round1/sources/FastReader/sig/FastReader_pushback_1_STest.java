package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

/**
 * Tests the {@code pushback(char)} method of {@link FastReader}.
 */
public class FastReader_pushback_1_STest {

    @Test
    public void testPushback() throws IOException {
        // Arrange: a FastReader over a known string.
        FastReader reader = new FastReader(new StringReader("ABC"));

        // Act & Assert: read the first character.
        int first = reader.read();
        assertEquals("First character should be 'A'", 'A', first);

        // Push back a different character.
        reader.pushback('Z');

        // The next read must return the pushed‑back character.
        int pushed = reader.read();
        assertEquals("Pushed‑back character should be returned", 'Z', pushed);

        // Subsequent reads should continue with the original stream.
        int second = reader.read();
        assertEquals("Second character after pushback should be 'B'", 'B', second);

        int third = reader.read();
        assertEquals("Third character after pushback should be 'C'", 'C', third);

        // End of stream should be indicated by -1.
        int eof = reader.read();
        assertEquals("End of stream should return -1", -1, eof);
    }
}
