package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_1_SBTest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();

        // Write three distinct values, exercising truncation to the low‑order byte.
        baos.write(0x41);      // 'A'  -> 0x41
        baos.write(0x1234);   // low byte 0x34
        baos.write(-1);       // low byte 0xFF

        // Verify that the internal buffer contains exactly those three bytes.
        byte[] expectedFirstThree = new byte[] { (byte)0x41, (byte)0x34, (byte)0xFF };
        assertArrayEquals("First three bytes are not as expected", expectedFirstThree, baos.toByteArray());
        assertEquals("Size after three writes", 3, baos.size());

        // Write enough additional bytes to force the stream to grow its internal buffer.
        for (int i = 0; i < 200; i++) {
            baos.write(i);
        }

        // Total size should now be 3 + 200.
        assertEquals("Size after additional writes", 203, baos.size());

        // Verify that the last byte written is the low‑order byte of 199 (i.e., (byte)199).
        byte[] allBytes = baos.toByteArray();
        assertEquals("Last byte does not match expected value", (byte)199, allBytes[allBytes.length - 1]);
    }
}
