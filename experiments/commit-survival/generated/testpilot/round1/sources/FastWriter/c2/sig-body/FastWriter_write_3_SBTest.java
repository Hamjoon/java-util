package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests for {@link FastWriter#write(String, int, int)}.
 */
public class FastWriter_write_3_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: a StringWriter to capture output and a FastWriter wrapping it.
        StringWriter underlying = new StringWriter();
        FastWriter fastWriter = new FastWriter(underlying);

        // Act: write a substring of "HelloWorld" (characters 2‑6 inclusive).
        fastWriter.write("HelloWorld", 2, 5);
        fastWriter.flush(); // ensure any buffered data is pushed to the underlying writer.

        // Assert: the underlying writer contains exactly the expected substring.
        assertEquals("lloWo", underlying.toString());

        // Act & Assert: after closing the FastWriter, further writes must throw IOException.
        fastWriter.close();
        try {
            fastWriter.write("abc", 0, 3);
            fail("Expected IOException because the FastWriter is closed.");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }
}
