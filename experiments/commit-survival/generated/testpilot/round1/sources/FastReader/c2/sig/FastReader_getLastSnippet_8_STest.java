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
        // Arrange – a short, known input string (shorter than any internal snippet buffer)
        String input = "TestSnippet";
        FastReader reader = new FastReader(new StringReader(input));

        // Act – consume the whole input
        while (reader.read() != -1) {
            // keep reading until EOF
        }

        // Retrieve the snippet that FastReader kept for the last characters read
        String snippet = reader.getLastSnippet();

        // Assert – for inputs shorter than the internal buffer the snippet should be the whole input
        assertEquals("The snippet returned by getLastSnippet() should match the whole input when the input length is less than the internal buffer size.",
                     input, snippet);
    }
}
