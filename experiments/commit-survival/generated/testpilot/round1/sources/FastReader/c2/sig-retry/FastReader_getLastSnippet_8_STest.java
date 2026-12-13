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

        // FastReader's public constructor requires a Reader and two int parameters:
        //   1) the size of the internal read buffer
        //   2) the size of the snippet buffer used by getLastSnippet()
        // Values of 1024 and 256 are comfortably larger than the test input length.
        FastReader reader = new FastReader(new StringReader(input), 1024, 256);

        // Act – consume the whole input
        while (reader.read() != -1) {
            // keep reading until EOF
        }

        // Retrieve the snippet that FastReader kept for the last characters read
        String snippet = reader.getLastSnippet();

        // Assert – for inputs shorter than the internal buffer the snippet should be the whole input
        assertEquals(
                "The snippet returned by getLastSnippet() should match the whole input when the input length is less than the internal buffer size.",
                input,
                snippet
        );
    }
}
