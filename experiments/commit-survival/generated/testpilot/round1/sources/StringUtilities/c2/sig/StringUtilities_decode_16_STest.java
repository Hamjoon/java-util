package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_STest {

    @Test
    public void testDecode() {
        // null input should return null
        assertNull(StringUtilities.decode(null));

        // empty string should return an empty byte array
        assertArrayEquals(new byte[0], StringUtilities.decode(""));

        // normal hex string (uppercase) – 00FF7A -> {0x00, (byte)0xFF, 0x7A}
        byte[] expected = new byte[] {0x00, (byte)0xFF, 0x7A};
        assertArrayEquals(expected, StringUtilities.decode("00FF7A"));

        // mixed‑case hex string – aBcD -> {0xAB, 0xCD}
        byte[] expectedMixed = new byte[] {(byte)0xAB, (byte)0xCD};
        assertArrayEquals(expectedMixed, StringUtilities.decode("aBcD"));
    }
}
