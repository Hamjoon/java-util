package com.cedarsoftware.util;

import com.cedarsoftware.util.FastWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.StringWriter;

/**
 * Tests for {@link FastWriter#close()}.
 */
public class FastWriter_close_5_SUTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: a FastWriter wrapping a StringWriter
        StringWriter stringWriter = new StringWriter();
        FastWriter fastWriter = new FastWriter(stringWriter);

        // Act: write some data and close the writer
        fastWriter.write("hello");
        fastWriter.flush();
        assertEquals("hello", stringWriter.toString());

        // First close should succeed
        fastWriter.close();

        // Closing again must be a no‑op and must not throw
        fastWriter.close();

        // After close, any further write operation must fail with IOException
        try {
            fastWriter.write("world");
            fail("Expected IOException when writing after FastWriter has been closed");
        } catch (IOException expected) {
            // Expected exception – test passes
        }
    }
}
