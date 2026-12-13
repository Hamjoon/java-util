package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests for {@link FastWriter#write(int)}.
 */
public class FastWriter_write_1_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: a StringWriter to capture the output
        StringWriter stringWriter = new StringWriter();
        FastWriter fastWriter = new FastWriter(stringWriter);

        // Act: write two characters using the int‑based write method
        fastWriter.write('A');   // 65
        fastWriter.write(66);    // 'B'

        // Ensure any buffered data is flushed to the underlying writer
        fastWriter.flush();

        // Assert: the underlying StringWriter contains exactly the characters written
        assertEquals("AB", stringWriter.toString());

        // Clean up
        fastWriter.close();
    }
}
