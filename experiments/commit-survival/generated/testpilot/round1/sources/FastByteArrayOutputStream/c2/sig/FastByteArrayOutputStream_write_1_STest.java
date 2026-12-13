package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_1_STest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // write a few distinct values, including a value that exceeds a byte
        out.write(0x00);          // 0
        out.write(0xFF);          // -1 as signed byte, but low‑order 8 bits = 0xFF
        out.write(0x123);         // low‑order 8 bits = 0x23

        byte[] expectedFirstThree = new byte[] {0x00, (byte)0xFF, 0x23};
        assertArrayEquals("First three bytes must match the low‑order 8 bits of the ints written",
                expectedFirstThree, out.toByteArray());

        // write enough bytes to force the internal buffer to grow (default buffer is 1024)
        int extraBytes = 2000;
        for (int i = 0; i < extraBytes; i++) {
            out.write(0x7A);      // arbitrary value
        }

        // total size should be 3 (previous) + extraBytes
        int expectedSize = 3 + extraBytes;
        assertEquals("Stream size after many writes", expectedSize, out.toByteArray().length);

        // verify that the last byte written is the one we expect
        byte[] data = out.toByteArray();
        assertEquals("Last byte must be the value written last",
                (byte)0x7A, data[data.length - 1]);
    }
}
