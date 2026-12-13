package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_1_STest {

    @Test
    public void testRead() {
        // Arrange: create a byte array with a mix of positive, zero, and negative (signed) values.
        byte[] data = new byte[] {
                0,                     // 0x00 -> 0
                1,                     // 0x01 -> 1
                2,                     // 0x02 -> 2
                (byte) 0x80,           // 0x80 -> -128 signed, 128 unsigned
                (byte) -1              // 0xFF -> -1 signed, 255 unsigned
        };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Act & Assert: read each byte and verify the unsigned int value returned.
        assertEquals(0,   stream.read());
        assertEquals(1,   stream.read());
        assertEquals(2,   stream.read());
        assertEquals(128, stream.read()); // 0x80 should be returned as 128
        assertEquals(255, stream.read()); // 0xFF should be returned as 255

        // After all bytes are consumed, read() must return -1 (EOF).
        assertEquals(-1, stream.read());

        // Subsequent reads should continue to return -1.
        assertEquals(-1, stream.read());
        assertEquals(-1, stream.read());
    }
}
