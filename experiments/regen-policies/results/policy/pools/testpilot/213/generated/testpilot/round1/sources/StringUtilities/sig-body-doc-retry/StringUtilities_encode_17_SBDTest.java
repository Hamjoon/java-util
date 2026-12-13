package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBDTest {

    @Test
    public void testEncode() {
        // Typical values, including a negative byte (0xFF) and a value that requires two hex digits.
        byte[] data = new byte[] { 0x00, 0x0F, 0x10, (byte) 0xAB, (byte) 0xFF };
        // Expected hex string – the current implementation produces upper‑case hex digits.
        String expected = "000F10ABFF";

        assertEquals("Encoding of mixed byte values failed", expected, StringUtilities.encode(data));

        // Edge case: empty array should produce an empty string.
        assertEquals("Encoding of empty array should be empty string", "", StringUtilities.encode(new byte[0]));
    }
}
