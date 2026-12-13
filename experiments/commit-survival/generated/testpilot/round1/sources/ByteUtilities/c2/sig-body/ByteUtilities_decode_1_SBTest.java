package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SBTest {

    @Test
    public void testDecode() {
        // Normal even‑length hex string (uppercase)
        byte[] result1 = ByteUtilities.decode("0A1B");
        assertArrayEquals(new byte[]{0x0A, 0x1B}, result1);

        // Normal even‑length hex string (mixed case)
        byte[] result2 = ByteUtilities.decode("aF");
        assertArrayEquals(new byte[]{(byte)0xAF}, result2);

        // Empty string should yield an empty array, not null
        byte[] empty = ByteUtilities.decode("");
        assertNotNull(empty);
        assertEquals(0, empty.length);

        // Odd length string should return null
        assertNull(ByteUtilities.decode("ABC"));
    }
}
