package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class FastWriter_flush_4_SBUTest {

    @Test
    public void testFlush() throws IOException {
        // Arrange: underlying writer that we can inspect
        StringWriter underlying = new StringWriter();
        FastWriter fastWriter = new FastWriter(underlying);

        // Act & Assert: write data but do NOT flush yet – buffer should not be written
        fastWriter.write("hello");
        assertEquals("Buffer should not be flushed automatically", "", underlying.toString());

        // Flush the FastWriter – this should flush the internal buffer to the underlying writer
        fastWriter.flush();
        assertEquals("After flush the buffered data must be written", "hello", underlying.toString());

        // Write more data and verify that it is still buffered
        fastWriter.write("world");
        assertEquals("Second write should still be buffered", "hello", underlying.toString());

        // Flush again and verify the new data is appended
        fastWriter.flush();
        assertEquals("Both writes should now be present after second flush", "helloworld", underlying.toString());

        // Finally, close the writer to clean up resources
        fastWriter.close();
    }
}
