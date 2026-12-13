package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBDTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Known byte values and their expected upper‑case hex representation
        // StringUtilities.encode returns upper‑case hex characters, so the expected
        // string must match that format.
        byte[] data = new byte[] { 0x00, 0x0F, (byte) 0xAB, (byte) 0xFF };
        assertEquals("000FABFF", StringUtilities.encode(data));

        // The method must not modify the original array
        byte[] originalCopy = data.clone();
        StringUtilities.encode(data);
        assertArrayEquals("Input array must remain unchanged", originalCopy, data);

        // Passing null should result in a NullPointerException
        try {
            StringUtilities.encode(null);
            fail("Expected NullPointerException when encoding a null byte array");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
