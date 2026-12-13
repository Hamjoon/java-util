package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SDTest {

    @Test
    public void testEncode() {
        // Typical byte array – verify two‑digit upper‑case hex per byte (ByteUtilities.encode returns upper‑case)
        byte[] typical = new byte[] {0x00, 0x0F, 0x10, (byte) 0xFF};
        assertEquals("000F10FF", ByteUtilities.encode(typical));

        // Empty array should yield an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Bytes with the high bit set (negative signed values) – ensure proper unsigned conversion
        byte[] negative = new byte[] {(byte) 0xAB, (byte) 0xCD, (byte) 0xEF};
        assertEquals("ABCDEF", ByteUtilities.encode(negative));
    }
}
