package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringReader;

/**
 * Tests for {@link FastReader#pushback(char)}.
 */
public class FastReader_pushback_1_STest {

    @Test
    public void testPushback() throws IOException {
        // Arrange: a FastReader over a known string.
        // The FastReader constructor requires a Reader and two int parameters
        // (buffer size and push‑back buffer size). Reasonable defaults are used.
        String source = "abc";
        FastReader reader = new FastReader(new StringReader(source), 1024, 10);

        // Act: read the first character.
        int first = reader.read();
        assertEquals("First read should return 'a'", 'a', first);

        // Push the character back onto the stream.
        reader.pushback((char) first);

        // Assert: the next read returns the same character again.
        int afterPushback = reader.read();
        assertEquals("After pushback, read should return the same character 'a'", 'a', afterPushback);

        // Further reads should continue normally.
        int second = reader.read();
        assertEquals("Second read after pushback should return 'b'", 'b', second);
        int third = reader.read();
        assertEquals("Third read should return 'c'", 'c', third);
        int eof = reader.read();
        assertEquals("After consuming all characters, read should return -1 (EOF)", -1, eof);
    }
}
