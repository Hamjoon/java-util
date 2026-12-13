package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link FastWriter#write(int)}.
 */
public class FastWriter_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: a StringWriter to capture the output
        StringWriter sink = new StringWriter();
        FastWriter writer = new FastWriter(sink);

        // Act: write a few different int values that represent characters
        writer.write('A');          // ASCII letter
        writer.write(0x20AC);       // Euro sign (Unicode)
        writer.write('\n');         // newline
        writer.flush();             // ensure everything is pushed to the underlying writer

        // Assert: the StringWriter contains the exact characters written
        String expected = "A\u20AC\n";
        assertEquals("FastWriter should correctly write int values as characters",
                     expected, sink.toString());

        // Clean up
        writer.close();
    }
}
