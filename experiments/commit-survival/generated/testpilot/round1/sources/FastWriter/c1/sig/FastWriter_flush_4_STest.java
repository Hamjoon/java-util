package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests the {@link FastWriter#flush()} method.
 */
public class FastWriter_flush_4_STest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: a StringWriter will capture the output of FastWriter.
        StringWriter underlying = new StringWriter();
        FastWriter fastWriter = new FastWriter(underlying);

        // Act: write some data but do NOT flush yet.
        fastWriter.write("Hello, FastWriter!");

        // Assert: the underlying writer should still be empty because FastWriter buffers.
        assertEquals("Underlying writer should be empty before flush", "", underlying.toString());

        // Act: now flush the FastWriter.
        fastWriter.flush();

        // Assert: the data must have been written to the underlying writer.
        assertEquals("Underlying writer should contain the flushed data",
                     "Hello, FastWriter!", underlying.toString());

        // Clean up
        fastWriter.close();
    }
}
