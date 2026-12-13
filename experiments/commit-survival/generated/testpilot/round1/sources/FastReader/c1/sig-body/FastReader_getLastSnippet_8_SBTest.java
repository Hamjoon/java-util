package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link FastReader#getLastSnippet()}.
 */
public class FastReader_getLastSnippet_8_SBTest {

    @Test
    public void testGetLastSnippet() throws Exception {
        // Create a FastReader instance (any constructor will do – we will inject the state via reflection)
        FastReader reader = new FastReader();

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
