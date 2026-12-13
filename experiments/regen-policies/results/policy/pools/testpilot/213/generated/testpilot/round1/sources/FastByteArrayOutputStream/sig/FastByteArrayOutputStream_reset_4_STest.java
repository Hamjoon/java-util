package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link FastByteArrayOutputStream#reset()} method.
 */
public class FastByteArrayOutputStream_reset_4_STest {

    @Test
    public void testReset() throws Exception {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write initial data and verify it is stored.
        byte[] first = "hello".getBytes(StandardCharsets.UTF_8);
        baos.write(first);
        assertEquals("Size after first write", first.length, baos.size());
        assertArrayEquals("Content after first write", first, baos.toByteArray());

        // Reset and verify the stream is empty.
        baos.reset();
        assertEquals("Size after reset", 0, baos.size());
        assertArrayEquals("Content after reset", new byte[0], baos.toByteArray());

        // Write new data after reset and verify it behaves like a fresh stream.
        byte[] second = "world".getBytes(StandardCharsets.UTF_8);
        baos.write(second);
        assertEquals("Size after second write", second.length, baos.size());
        assertArrayEquals("Content after second write", second, baos.toByteArray());
    }
}
