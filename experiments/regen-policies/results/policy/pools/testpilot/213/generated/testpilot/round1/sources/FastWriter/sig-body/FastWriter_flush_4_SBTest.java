package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests the {@link FastWriter#flush()} method.
 * The test verifies that:
 * <ul>
 *   <li>The internal buffer is flushed to the underlying writer.</li>
 *   <li>The underlying writer's {@code flush()} method is invoked.</li>
 * </ul>
 */
public class FastWriter_flush_4_SBTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: create a spy around a StringWriter so we can verify flush() calls.
        StringWriter realWriter = new StringWriter();
        StringWriter writerSpy = Mockito.spy(realWriter);

        // FastWriter buffers output; create it with the spied writer.
        FastWriter fastWriter = new FastWriter(writerSpy);

        // Act: write a small amount of data that will stay in FastWriter's internal buffer.
        fastWriter.write("abc");

        // Before flushing, the underlying writer should still be empty because FastWriter buffers.
        assertEquals("Underlying writer should be empty before flush", "", writerSpy.toString());

        // Flush the FastWriter – this should flush its internal buffer and then flush the underlying writer.
        fastWriter.flush();

        // Assert: the data written to FastWriter must now be present in the underlying writer.
        assertEquals("Data should be flushed to the underlying writer", "abc", writerSpy.toString());

        // Verify that the underlying writer's flush() method was indeed called exactly once.
        Mockito.verify(writerSpy, Mockito.times(1)).flush();
    }
}
