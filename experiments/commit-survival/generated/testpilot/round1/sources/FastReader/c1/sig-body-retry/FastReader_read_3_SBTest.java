package com.cedarsoftware.util;

import com.cedarsoftware.util.FastReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.StringReader;

/**
 * Tests for {@link FastReader#read()}.
 */
public class FastReader_read_3_SBTest {

    @Test
    public void testRead() throws Exception {
        // Arrange: a simple string source
        String source = "Hello";
        // FastReader's constructor requires a Reader and two int parameters (buffer size and push‑back size)
        FastReader reader = new FastReader(new StringReader(source), 1024, 0);

        // Act & Assert: read each character and verify the returned int matches the char value
        for (int i = 0; i < source.length(); i++) {
            int ch = reader.read();
            assertEquals("Character at index " + i + " should match",
                         (int) source.charAt(i), ch);
        }

        // After the last character the reader should return -1 (EOF)
        assertEquals("EOF should be indicated by -1", -1, reader.read());

        // Close the reader and verify that subsequent reads throw the expected IOException
        reader.close();
        try {
            reader.read();
            fail("Expected IOException after the FastReader has been closed");
        } catch (IOException e) {
            // The message is defined in FastReader.read()
            assertThat(e.getMessage(), Matchers.containsString("FastReader stream is closed"));
        }
    }
}
