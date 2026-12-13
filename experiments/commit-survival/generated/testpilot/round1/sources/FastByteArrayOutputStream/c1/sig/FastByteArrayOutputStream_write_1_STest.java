package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_1_STest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Write a single byte and verify size and content
        out.write(0xAB);
        assertEquals("Size after first write should be 1", 1, out.size());
        assertEquals("First byte should match the written value", (byte) 0xAB, out.toByteArray()[0]);

        // Write a value larger than 255 to ensure only low 8 bits are stored
        out.write(0x123); // 0x123 = 291 decimal, low 8 bits = 0x23
        assertEquals("Size after second write should be 2", 2, out.size());

        byte[] result = out.toByteArray();
        assertEquals("First byte should remain unchanged", (byte) 0xAB, result[0]);
        assertEquals("Second byte should be low 8 bits of 0x123", (byte) 0x23, result[1]);
    }
}
