package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_1_STest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Write a few normal byte values
        out.write(0xAB);
        out.write(0xCD);
        out.write(0xEF);

        // Write a value larger than 255 – only the low‑order byte should be kept
        out.write(0x123); // low 8 bits = 0x23

        // Verify the internal buffer contains the expected bytes and size is correct
        byte[] expected = new byte[] {
                (byte) 0xAB,
                (byte) 0xCD,
                (byte) 0xEF,
                (byte) 0x23
        };
        assertArrayEquals("Buffer should contain the written bytes (low 8 bits only)", expected, out.toByteArray());
        assertEquals("Size should reflect number of bytes written", 4, out.size());

        // Write a negative int – the low‑order byte should be 0xFF
        out.write(-1);
        byte[] expectedAfterNeg = new byte[] {
                (byte) 0xAB,
                (byte) 0xCD,
                (byte) 0xEF,
                (byte) 0x23,
                (byte) 0xFF
        };
        assertArrayEquals("Negative int should be written as 0xFF", expectedAfterNeg, out.toByteArray());
        assertEquals("Size should be incremented after writing another byte", 5, out.size());
    }
}
