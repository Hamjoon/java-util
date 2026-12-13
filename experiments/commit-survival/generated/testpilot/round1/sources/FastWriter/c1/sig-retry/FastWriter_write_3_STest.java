package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests the {@link FastWriter#write(String, int, int)} method.
 */
public class FastWriter_write_3_STest {

    @Test
    public void testWrite() throws IOException {
        // Arrange: a FastWriter that writes to an internal StringWriter (its toString() reflects the buffer)
        StringWriter buffer = new StringWriter();
        FastWriter writer = new FastWriter(buffer);

        // The source string and the expected slice
        String source = "HelloWorld";
        int offset = 2;   // start at 'l' (0‑based)
        int length = 5;   // "lloWo"

        // Act: write a sub‑range of the source string
        writer.write(source, offset, length);
        writer.flush();   // ensure any buffered data is committed

        // Assert: the writer's internal buffer should contain exactly the requested slice
        assertEquals("The writer should contain the substring defined by offset and length",
                     "lloWo", buffer.toString());

        // Additional sanity checks: writing zero characters should not change the buffer
        writer.write(source, 0, 0);
        assertEquals("Writer content must remain unchanged after a zero‑length write",
                     "lloWo", buffer.toString());

        // Writing the whole string should append correctly
        writer.write(source, 0, source.length());
        assertEquals("Writer should now contain the previous content followed by the full string",
                     "lloWoHelloWorld", buffer.toString());
    }
}
