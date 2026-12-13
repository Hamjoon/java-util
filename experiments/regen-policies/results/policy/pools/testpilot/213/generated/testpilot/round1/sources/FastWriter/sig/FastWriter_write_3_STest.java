package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests for {@link FastWriter#write(String, int, int)}.
 */
public class FastWriter_write_3_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: a StringWriter to capture the output and a FastWriter that delegates to it.
        StringWriter sink = new StringWriter();
        FastWriter writer = new FastWriter(sink);

        // Act: write a substring of the source string.
        String source = "HelloWorld";
        // Write characters from index 2 (inclusive) for a length of 5 -> "lloWo"
        writer.write(source, 2, 5);
        writer.flush(); // ensure all buffered data is pushed to the sink

        // Assert: the sink contains exactly the expected substring.
        assertEquals("lloWo", sink.toString());

        // Additional sanity checks: writing an empty range should not change the output.
        writer.write(source, 0, 0);
        writer.flush();
        assertEquals("lloWo", sink.toString());

        // Write the remainder of the string to verify successive writes concatenate correctly.
        writer.write(source, 7, 3); // "rld"
        writer.flush();
        assertEquals("lloWorld", sink.toString());

        // Clean up
        writer.close();
    }
}
