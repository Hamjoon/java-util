package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests the {@code write(char[], int, int)} method of {@link FastWriter}.
 */
public class FastWriter_write_2_STest {

    @Test
    public void testWrite() throws IOException {
        // Prepare a source character array.
        char[] source = "HelloWorld".toCharArray();

        // Use a StringWriter as the underlying destination so we can inspect the result.
        StringWriter sink = new StringWriter();
        FastWriter writer = new FastWriter(sink);

        // Write the first half ("Hello") and then the second half ("World") using the
        // (char[], int, int) overload.
        writer.write(source, 0, 5);   // writes "Hello"
        writer.write(source, 5, 5);   // writes "World"

        // Ensure all buffered data is flushed to the underlying StringWriter.
        writer.flush();

        // Verify that the combined output matches the original string.
        assertEquals("HelloWorld", sink.toString());

        // Additional sanity check: writing with an offset of 0 and length 0 should not change output.
        writer.write(source, 0, 0);
        writer.flush();
        assertEquals("HelloWorld", sink.toString());
    }
}
