package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;

/**
 * Tests for {@link FastWriter#write(int)}.
 */
public class FastWriter_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: a StringWriter to capture output and a FastWriter wrapping it.
        StringWriter stringWriter = new StringWriter();
        FastWriter fastWriter = new FastWriter(stringWriter);

        // Act: write two characters using the int‑based write method.
        fastWriter.write('Z');          // direct char literal
        fastWriter.write(0x41);        // hexadecimal int for 'A'

        // Ensure any buffered data is flushed to the underlying StringWriter.
        fastWriter.flush();

        // Assert: the underlying StringWriter contains exactly the characters written.
        assertEquals("ZA", stringWriter.toString());
    }
}
