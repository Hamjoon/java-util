package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests the {@link FastWriter#write(int)} method.
 */
public class FastWriter_write_1_SBTest {

    @Test
    public void testWrite() throws Exception {
        // Normal write – the character should be buffered and flushed to the underlying writer.
        StringWriter underlying = new StringWriter();
        FastWriter writer = new FastWriter(underlying);

        writer.write('A');          // write a single character
        writer.flush();            // force buffer to be written out
        assertEquals("A", underlying.toString());

        // After the writer is closed its internal stream is set to null.
        // Any subsequent write should throw an IOException with the expected message.
        writer.close();
        try {
            writer.write('B');
            fail("Expected IOException because the FastWriter stream is closed.");
        } catch (IOException e) {
            assertEquals("FastWriter stream is closed.", e.getMessage());
        }
    }
}
