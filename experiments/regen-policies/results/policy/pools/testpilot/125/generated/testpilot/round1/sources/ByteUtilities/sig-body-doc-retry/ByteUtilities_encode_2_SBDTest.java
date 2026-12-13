package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SBDTest {

    @Test
    public void testEncode() {
        // Typical byte values, including zero, a low nibble, a high nibble and the max byte value.
        byte[] data = new byte[] {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String encoded = ByteUtilities.encode(data);
        // Expected hex string uses upper‑case digits as returned by ByteUtilities.encode.
        assertEquals("000FA5FF", encoded);

        // Empty array should produce an empty string.
        byte[] empty = new byte[0];
        assertEquals("", ByteUtilities.encode(empty));

        // Passing null should result in a NullPointerException (the method does not guard against null).
        try {
            ByteUtilities.encode(null);
            fail("Expected NullPointerException when encoding a null array");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
