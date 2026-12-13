package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_STest {

    @Test
    public void testDecodeNull() {
        // The current implementation throws NPE for null input, so we assert that behavior.
        assertThrows(NullPointerException.class, () -> StringUtilities.decode(null));
    }

    @Test
    public void testDecodeEmptyString() {
        // empty string should return an empty byte array
        assertArrayEquals(new byte[0], StringUtilities.decode(""));
    }

    @Test
    public void testDecodeUppercaseHex() {
        // normal hex string (uppercase) – 00FF7A -> {0x00, (byte)0xFF, 0x7A}
        byte[] expected = new byte[] {0x00, (byte)0xFF, 0x7A};
        assertArrayEquals(expected, StringUtilities.decode("00FF7A"));
    }

    @Test
    public void testDecodeMixedCaseHex() {
        // mixed‑case hex string – aBcD -> {0xAB, 0xCD}
        byte[] expectedMixed = new byte[] {(byte)0xAB, (byte)0xCD};
        assertArrayEquals(expectedMixed, StringUtilities.decode("aBcD"));
    }
}
