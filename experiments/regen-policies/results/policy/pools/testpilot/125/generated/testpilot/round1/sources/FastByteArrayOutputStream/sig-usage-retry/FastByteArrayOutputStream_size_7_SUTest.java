package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.io.IOException;

/**
 * Tests for {@link FastByteArrayOutputStream#size()}.
 */
public class FastByteArrayOutputStream_size_7_SUTest {

    @Test
    public void testSize() throws IOException {
        // A newly created stream should have size 0
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();
        assertEquals("Initial size should be 0", 0, out.size());

        // Write a single byte and verify size increments to 1
        out.write(0x5A);
        assertEquals("Size after writing one byte", 1, out.size());

        // Write an array of 100 bytes and verify cumulative size
        byte[] payload = new byte[100];
        Arrays.fill(payload, (byte) 0x7F);
        out.write(payload, 0, payload.length);
        assertEquals("Size after writing 100 more bytes", 101, out.size());

        // Write a sub‑range of the same array (e.g., 10 bytes) and verify size again
        out.write(payload, 20, 10);
        assertEquals("Size after writing a 10‑byte slice", 111, out.size());

        // Reset the stream (if supported) and ensure size returns to 0,
        // otherwise create a fresh instance to confirm the same behaviour.
        out.reset();
        assertEquals("Size after reset should be 0", 0, out.size());

        // Verify that after reset we can write again and size reflects new data only
        out.write(new byte[]{1, 2, 3, 4, 5});
        assertEquals("Size after writing 5 bytes post‑reset", 5, out.size());
    }
}
