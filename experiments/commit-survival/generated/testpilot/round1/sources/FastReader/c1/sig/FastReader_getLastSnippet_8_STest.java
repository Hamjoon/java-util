package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests for {@link FastReader#getLastSnippet()}.
 */
public class FastReader_getLastSnippet_8_STest {

    @Test
    public void testGetLastSnippet() throws Exception {
        // Prepare a known input string.
        String input = "Hello World! This is a test.";
        FastReader reader = new FastReader(new StringReader(input));

        // Read the first five characters: "Hello"
        for (int i = 0; i < 5; i++) {
            int ch = reader.read();               // read() returns the character as an int
            assertTrue("Unexpected end of stream", ch != -1);
        }

        // The last snippet should now contain exactly the characters we have read.
        String snippet = reader.getLastSnippet();
        assertEquals("Snippet after reading 'Hello' should match", "Hello", snippet);

        // Read additional characters to exceed the typical snippet buffer size (10 chars).
        // FastReader keeps only the most recent characters; after reading 15 more chars,
        // the snippet should contain the last 10 characters read.
        for (int i = 0; i < 15; i++) {
            int ch = reader.read();
            assertTrue("Unexpected end of stream while advancing", ch != -1);
        }

        // At this point we have read "Hello World! Th" (total 20 chars).
        // The last 10 characters are "ld! Th".
        // FastReader's getLastSnippet() implementation returns up to the last 10 characters.
        // The exact length may vary, but we can assert that the snippet ends with the
        // expected tail and that its length does not exceed 10.
        snippet = reader.getLastSnippet();
        assertTrue("Snippet should not be longer than 10 characters", snippet.length() <= 10);
        assertTrue("Snippet should end with the expected tail", snippet.endsWith("ld! Th"));
    }
}
