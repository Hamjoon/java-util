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
        // FastReader requires a Reader, a buffer size and a snippet size.
        // Use a reasonable buffer size (e.g., 1024) and a snippet size of 10 characters.
        FastReader reader = new FastReader(new StringReader(input), 1024, 10);

        // Read the first five characters: "Hello"
        for (int i = 0; i < 5; i++) {
            int ch = reader.read();               // read() returns the character as an int
            assertTrue("Unexpected end of stream", ch != -1);
        }

        // The last snippet should now contain exactly the characters we have read.
        String snippet = reader.getLastSnippet();
        assertEquals("Snippet after reading 'Hello' should match", "Hello", snippet);

        // Read additional characters to fill the snippet buffer.
        // After reading 10 more characters we will have consumed
        // "Hello World! Th" (total 15 characters). The last 10 characters are
        // " World! Th", which ends with "ld! Th".
        for (int i = 0; i < 10; i++) {
            int ch = reader.read();
            assertTrue("Unexpected end of stream while advancing", ch != -1);
        }

        // Verify the snippet: it must be at most 10 characters and end with the expected tail.
        snippet = reader.getLastSnippet();
        assertTrue("Snippet should not be longer than 10 characters", snippet.length() <= 10);
        assertTrue("Snippet should end with the expected tail", snippet.endsWith("ld! Th"));
    }
}
