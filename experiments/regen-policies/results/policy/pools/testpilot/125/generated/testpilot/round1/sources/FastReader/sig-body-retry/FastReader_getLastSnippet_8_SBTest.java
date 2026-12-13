package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;

public class FastReader_getLastSnippet_8_SBTest {

    @Test
    public void testGetLastSnippet() throws Exception {
        // Arrange: FastReader over a known input string.
        // The FastReader constructor requires a Reader, a buffer size, and a snippet size.
        FastReader fr = new FastReader(new StringReader("Hello World"), 1024, 1024);

        // Act & Assert: before any read the snippet should be empty.
        assertEquals("", fr.getLastSnippet());

        // Act: read the first five characters ("Hello").
        for (int i = 0; i < 5; i++) {
            int ch = fr.read();
            assertTrue("Unexpected end of stream while reading first five chars", ch != -1);
        }

        // Assert: snippet now contains exactly the characters read so far.
        assertEquals("Hello", fr.getLastSnippet());

        // Act: read the remainder of the stream.
        int ch;
        while ((ch = fr.read()) != -1) {
            // consume remaining characters
        }

        // Assert: after consuming the whole stream the snippet reflects the full input.
        assertEquals("Hello World", fr.getLastSnippet());
    }
}
