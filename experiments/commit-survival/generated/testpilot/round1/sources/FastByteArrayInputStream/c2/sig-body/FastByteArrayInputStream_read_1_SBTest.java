package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_1_SBTest {

    @Test
    public void testRead() {
        // Arrange: a byte array containing edge values, including a negative byte (255)
        byte[] source = new byte[] { 0, 1, 2, (byte) 0xFF };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(source);

        // Act & Assert: read each byte and verify the unsigned int result
        assertEquals(0,   stream.read()); // 0x00 -> 0
        assertEquals(1,   stream.read()); // 0x01 -> 1
        assertEquals(2,   stream.read()); // 0x02 -> 2
        assertEquals(255, stream.read()); // 0xFF (signed -1) -> 255 after & 0xff

        // After all bytes are consumed, read() must return -1
        assertEquals(-1, stream.read());
        // Subsequent reads should continue to return -1
        assertEquals(-1, stream.read());
    }
}
