package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_1_SBTest {

    @Test
    public void testWrite() {
        // Create a stream with a tiny initial buffer to force a resize on the third write.
        FastByteArrayOutputStream out = new FastByteArrayOutputStream(2);

        // Write three distinct values, including a value larger than a byte to verify truncation.
        out.write(0x41);          // 'A'  -> 0x41
        out.write(0xFF);          // -1   -> 0xFF
        out.write(0x123);         // 0x123 -> low byte 0x23

        // Verify that the internal count (size) matches the number of bytes written.
        assertEquals("Stream size should be 3 after three writes", 3, out.size());

        // Verify that the bytes stored are exactly the low‑order 8 bits of the ints supplied.
        byte[] expected = new byte[] { (byte)0x41, (byte)0xFF, (byte)0x23 };
        assertArrayEquals("Byte content should match the written values", expected, out.toByteArray());

        // Additional sanity check: writing a negative int should also be truncated to its low byte.
        out.write(-5); // low byte 0xFB
        assertEquals(4, out.size());
        byte[] expected2 = new byte[] { (byte)0x41, (byte)0xFF, (byte)0x23, (byte)0xFB };
        assertArrayEquals("Byte content after writing a negative int", expected2, out.toByteArray());
    }
}
