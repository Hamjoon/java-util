package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringReader;

/**
 * Tests for {@link FastReader#getLastSnippet()}.
 */
public class FastReader_getLastSnippet_8_STest {

    @Test
    public void testGetLastSnippet() throws Exception {
        // Prepare a known input string.
        String input = "The quick brown fox jumps over the lazy dog";
        FastReader reader = new FastReader(new StringReader(input));

        // Before any read operation the snippet should be empty.
        assertEquals("Snippet should be empty before reading", "", reader.getLastSnippet());

        // Read the first 15 characters one by one.
        int lastRead = -1;
        for (int i = 0; i < 15; i++) {
            lastRead = reader.read(); // read returns the int value of the character
        }
        // Verify that a character was indeed read.
        assertTrue("No character was read", lastRead != -1);
        char lastChar = (char) lastRead;

        // The snippet should now contain the characters that have been read
        // and must end with the last character read.
        String snippet = reader.getLastSnippet();
        assertThat("Snippet should contain the characters read so far",
                snippet, Matchers.containsString(input.substring(0, 15)));
        assertThat("Snippet should end with the last character read",
                snippet, Matchers.endsWith(String.valueOf(lastChar)));

        // Read the remainder of the stream.
        while (reader.read() != -1) {
            // consume all remaining characters
        }

        // After the whole input has been consumed, the snippet should contain the
        // entire input (or at least the tail of it). We assert that it ends with the
        // final character of the input and that it contains a known substring.
        String finalSnippet = reader.getLastSnippet();
        char finalChar = input.charAt(input.length() - 1);
        assertThat("Final snippet should end with the last character of the input",
                finalSnippet, Matchers.endsWith(String.valueOf(finalChar)));
        assertThat("Final snippet should contain a known substring from the input",
                finalSnippet, Matchers.containsString("lazy dog"));
    }
}
