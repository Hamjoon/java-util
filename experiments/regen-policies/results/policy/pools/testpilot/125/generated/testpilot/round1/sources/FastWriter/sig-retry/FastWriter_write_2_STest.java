package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests the {@link FastWriter#write(char[], int, int)} method.
 */
public class FastWriter_write_2_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: a FastWriter that writes into a StringWriter so we can inspect the result.
        StringWriter sink = new StringWriter();
        FastWriter writer = new FastWriter(sink);
        char[] source = "HelloWorld".toCharArray();

        // Act: write the first half, then the second half using the (char[], off, len) overload.
        writer.write(source, 0, 5);   // writes "Hello"
        writer.write(source, 5, 5);   // writes "World"
        writer.flush();               // ensure all buffered data is pushed to the underlying writer

        // Assert: the writer's content should be the concatenation of the two writes.
        assertEquals("HelloWorld", sink.toString());

        // Additional sanity checks: writing with zero length should not change the output.
        writer.write(source, 0, 0);
        writer.flush();
        assertEquals("HelloWorld", sink.toString());

        // Writing a subset again (e.g., "loWo") should append correctly.
        writer.write(source, 3, 4);   // writes "loWo"
        writer.flush();
        assertEquals("HelloWorldloWo", sink.toString());

        // Clean up
        writer.close();
    }
}
