package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SBDTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Verify conversion of a mixed set of bytes, including signed values
        byte[] data = new byte[] {
                0x00,               // 0
                0x0F,               // 15
                0x10,               // 16
                (byte) 0xAB,        // -85 (hex AB)
                (byte) 0xFF         // -1  (hex FF)
        };
        // Expected hex string (upper‑case) – two characters per byte
        String expected = "000F10ABFF";

        assertEquals(expected, ByteUtilities.encode(data));
    }
}
