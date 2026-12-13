package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_STest {

    @Test
    public void testDecode() {
        // Normal even‑length hex string (upper case)
        byte[] result = ByteUtilities.decode("0A1B");
        assertArrayEquals(new byte[]{0x0A, 0x1B}, result);

        // Normal even‑length hex string (lower case)
        result = ByteUtilities.decode("ff");
        assertArrayEquals(new byte[]{(byte) 0xFF}, result);

        // Empty string should yield null (the current implementation returns null for empty input)
        result = ByteUtilities.decode("");
        assertNull("Decoding an empty string should return null", result);

        // Odd‑length string – the implementation pads with a leading zero
        result = ByteUtilities.decode("A");
        assertArrayEquals(new byte[]{0x0A}, result);

        // Invalid characters should cause an IllegalArgumentException
        try {
            ByteUtilities.decode("G1");
            fail("Expected IllegalArgumentException for non‑hex characters");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
