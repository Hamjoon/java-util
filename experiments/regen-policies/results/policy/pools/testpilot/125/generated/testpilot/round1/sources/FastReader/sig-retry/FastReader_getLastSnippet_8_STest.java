package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.io.IOException;

/**
 * Tests for {@link FastReader#getLastSnippet()}.
 */
public class FastReader_getLastSnippet_8_STest {

    @Test
    public void testGetLastSnippet() throws IOException {
        // Arrange: create a FastReader over a known string.
        // The FastReader constructor requires a Reader and two int parameters:
        //   - buffer size
        //   - maximum snippet length
        // Reasonable defaults (e.g., 1024 for the buffer and 10 for the snippet) are used.
        String source = "abc";
        FastReader reader = new FastReader(new StringReader(source), 1024, 10);

        // Act: read the first character.
        int firstChar = reader.read(); // should read 'a'

        // Assert: the returned character is correct.
        assertEquals('a', firstChar);

        // The last snippet should now contain the character that was just read.
        String lastSnippet = reader.getLastSnippet();

        // Verify that the snippet is exactly the character read, as a String.
        assertNotNull("Last snippet should not be null after a successful read", lastSnippet);
        assertEquals("The last snippet should match the character that was read", "a", lastSnippet);
    }
}
