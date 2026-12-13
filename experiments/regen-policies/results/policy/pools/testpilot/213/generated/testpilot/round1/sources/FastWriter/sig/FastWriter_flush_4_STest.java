package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests the {@code flush()} method of {@link FastWriter}.
 * The test verifies that data written to the FastWriter is not
 * forwarded to the underlying writer until {@code flush()} is called,
 * and that a subsequent flush does not duplicate the output.
 */
public class FastWriter_flush_4_STest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: an underlying writer that we can inspect
        StringWriter underlying = new StringWriter();

        // FastWriter is expected to buffer writes and delegate to the underlying writer on flush()
        FastWriter writer = new FastWriter(underlying);

        // Act: write some data but do NOT flush yet
        writer.write("JUnit");

        // Assert: the underlying writer should still be empty because FastWriter buffers the data
        assertEquals("Underlying writer should not have received data before flush", "", underlying.toString());

        // Act: flush the FastWriter
        writer.flush();

        // Assert: after flushing, the data must be present in the underlying writer
        assertEquals("Underlying writer should contain the flushed data", "JUnit", underlying.toString());

        // Act: flush again (idempotent operation)
        writer.flush();

        // Assert: a second flush must not duplicate the data
        assertEquals("Data should not be duplicated after a second flush", "JUnit", underlying.toString());

        // Clean up
        writer.close();
    }
}
