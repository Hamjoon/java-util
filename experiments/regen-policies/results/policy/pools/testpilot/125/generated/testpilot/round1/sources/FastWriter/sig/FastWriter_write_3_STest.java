package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests the FastWriter.write(String, int, int) method.
 */
public class FastWriter_write_3_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: a StringWriter to capture the output and a FastWriter that wraps it.
        StringWriter underlying = new StringWriter();
        FastWriter fastWriter = new FastWriter(underlying);

        // The source string and the expected substring.
        String source = "HelloWorld";
        int offset = 2;   // points to the character 'l' (0‑based)
        int length = 5;   // "lloWo"

        // Act: write the specified range.
        fastWriter.write(source, offset, length);
        fastWriter.flush(); // ensure all buffered data is pushed to the underlying writer

        // Assert: the underlying writer contains exactly the expected substring.
        assertEquals("lloWo", underlying.toString());
    }
}
