package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests the {@link FastReader#getLastSnippet()} method.
 * The test reads a token from the FastReader and verifies that the snippet
 * returned matches the token that was read.
 */
public class FastReader_getLastSnippet_8_SBTest {

    @Test
    public void testGetLastSnippet() {
        // Arrange: create a FastReader over a known input string.
        String input = "hello world";
        FastReader reader = new FastReader(new StringReader(input));

        // Act: read the first token using the public API.
        // FastReader's next() method returns the next whitespace‑delimited token.
        String token = reader.next();   // expected to be "hello"

        // Retrieve the snippet that FastReader stored for the last token.
        String snippet = reader.getLastSnippet();

        // Assert: the snippet must be identical to the token that was read.
        assertEquals("The snippet returned by getLastSnippet() should match the token read",
                     token, snippet);
    }
}
