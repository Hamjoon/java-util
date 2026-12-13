package com.cedarsoftware.util;

import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link FastReader#getLastSnippet()}.
 */
public class FastReader_getLastSnippet_8_SBTest {

    @Test
    public void testGetLastSnippet() throws Exception {
        // FastReader does not have a no‑arg constructor. Use the public constructor that
        // accepts a Reader and two ints (buffer size and initial position). The actual
        // values are irrelevant because we will overwrite the internal state via reflection.
        FastReader reader = new FastReader(new StringReader(""), 0, 0);

        // ---- Scenario 1: normal snippet ----
        // Prepare internal buffer and position
        char[] buffer = "HelloWorld".toCharArray();
        int position = 5; // we expect "Hello"

        // Use reflection to set the private fields 'buf' and 'position'
        Field bufField = FastReader.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(reader, buffer);

        Field posField = FastReader.class.getDeclaredField("position");
        posField.setAccessible(true);
        posField.setInt(reader, position);

        // Verify the snippet
        String snippet = reader.getLastSnippet();
        assertEquals("Hello", snippet);

        // ---- Scenario 2: empty snippet (position == 0) ----
        posField.setInt(reader, 0);
        snippet = reader.getLastSnippet();
        assertEquals("", snippet);

        // ---- Scenario 3: full buffer (position == buffer length) ----
        posField.setInt(reader, buffer.length);
        snippet = reader.getLastSnippet();
        assertEquals("HelloWorld", snippet);
    }
}
