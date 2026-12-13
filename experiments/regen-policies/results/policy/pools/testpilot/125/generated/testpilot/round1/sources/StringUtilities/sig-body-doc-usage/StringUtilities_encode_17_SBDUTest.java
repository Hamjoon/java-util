package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBDUTest {

    @Test
    public void testEncode() {
        // Normal case – three bytes
        byte[] data = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        assertEquals("1F8B3C", StringUtilities.encode(data));

        // Include a zero, a high‑order nibble and a negative byte (0xFF == -1)
        byte[] data2 = new byte[] {(byte)0x00, (byte)0xAB, (byte)0xFF};
        assertEquals("00ABFF", StringUtilities.encode(data2));

        // Empty array should yield an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Null input – the implementation uses a StringBuilder and will throw NPE
        try {
            StringUtilities.encode(null);
            fail("Expected NullPointerException when encoding a null byte array");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
