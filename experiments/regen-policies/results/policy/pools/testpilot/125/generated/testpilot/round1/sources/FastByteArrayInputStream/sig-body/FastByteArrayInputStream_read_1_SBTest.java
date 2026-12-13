package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_1_SBTest {

    @Test
    public void testRead() {
        // Normal data array with a mix of positive and negative byte values
        byte[] data = new byte[] {0, 1, -1, 127, -128};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Verify each byte is read as an unsigned int (0‑255) and the stream advances correctly
        assertEquals(0,   in.read());   // 0x00 -> 0
        assertEquals(1,   in.read());   // 0x01 -> 1
        assertEquals(255, in.read());   // 0xFF (-1) -> 255
        assertEquals(127, in.read());   // 0x7F -> 127
        assertEquals(128, in.read());   // 0x80 (-128) -> 128

        // After all bytes are consumed, read() should return -1
        assertEquals(-1, in.read());
        // Subsequent calls must continue to return -1
        assertEquals(-1, in.read());

        // Edge case: an empty byte array should immediately return -1
        FastByteArrayInputStream empty = new FastByteArrayInputStream(new byte[0]);
        assertEquals(-1, empty.read());
    }
}
