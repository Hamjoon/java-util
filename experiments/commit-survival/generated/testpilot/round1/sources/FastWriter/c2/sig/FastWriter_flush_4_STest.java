package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests the {@link FastWriter#flush()} method.
 */
public class FastWriter_flush_4_STest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: a StringWriter to capture the output of FastWriter
        StringWriter underlying = new StringWriter();
        FastWriter fastWriter = new FastWriter(underlying);

        // Act: write some data but do not flush yet
        fastWriter.write("Hello, FastWriter!");

        // At this point the underlying writer may still be empty if FastWriter buffers internally.
        // The exact behaviour is not important for this test – we only care that after flush
        // the data is present in the underlying writer.
        // (If FastWriter writes through immediately the assertion will still hold.)
        // Ensure no exception is thrown before flush.
        assertNotNull(underlying);

        // Flush the FastWriter, which should propagate the buffered data to the underlying writer.
        fastWriter.flush();

        // Assert: the underlying writer now contains the data that was written.
        assertEquals("Hello, FastWriter!", underlying.toString());

        // Clean up
        fastWriter.close();
    }
}
