package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_1_SBTest {

    @Test
    public void testRead() {
        // Arrange: a byte array containing a mix of positive, zero and negative values.
        // Negative values should be returned as unsigned (0‑255) by read().
        byte[] source = new byte[] { 0, 1, -1, 127, -128 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(source);

        // Act & Assert: read each byte and verify the unsigned conversion.
        assertEquals(0,   stream.read());   // 0x00
        assertEquals(1,   stream.read());   // 0x01
        assertEquals(255, stream.read());   // 0xFF (originally -1)
        assertEquals(127, stream.read());   // 0x7F
        assertEquals(128, stream.read());   // 0x80 (originally -128)

        // After all bytes have been consumed, read() must return -1.
        assertEquals(-1, stream.read());
        // Subsequent calls should continue to return -1.
        assertEquals(-1, stream.read());
    }
}
