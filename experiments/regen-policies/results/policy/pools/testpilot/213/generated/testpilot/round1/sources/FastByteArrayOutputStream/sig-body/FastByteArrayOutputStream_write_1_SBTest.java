package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_write_1_SBTest {

    @Test
    public void testWrite() {
        FastByteArrayOutputStream out = new FastByteArrayOutputStream();

        // Write a normal ASCII character
        out.write('A');               // 0x41
        // Write a value that requires truncation to a single byte (0xFF -> -1 as signed byte)
        out.write(0xFF);
        // Write zero
        out.write(0);
        // Write a value larger than 255 to verify only low 8 bits are used (300 -> 0x2C)
        out.write(300);

        // Verify the size (count) is correct
        assertEquals("Unexpected size after writes", 4, out.size());

        // Verify the actual byte content
        byte[] expected = new byte[] {
                (byte) 0x41,
                (byte) 0xFF,
                (byte) 0x00,
                (byte) 0x2C
        };
        assertArrayEquals("Byte content does not match expected values", expected, out.toByteArray());

        // Additional sanity: writing after the buffer has grown should still work
        out.write('Z'); // 0x5A
        assertEquals("Size should have increased after additional write", 5, out.size());
        byte[] extended = out.toByteArray();
        assertEquals("Last byte should be 'Z'", (byte) 'Z', extended[4]);
    }
}
