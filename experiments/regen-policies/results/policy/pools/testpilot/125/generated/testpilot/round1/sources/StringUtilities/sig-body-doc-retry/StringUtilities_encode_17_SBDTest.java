package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBDTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Typical values – verify correct two‑character hex per byte (upper‑case, as the implementation returns)
        byte[] mixed = new byte[] {
                0x00,               // 00
                0x0F,               // 0F
                0x10,               // 10
                (byte) 0xFF,        // FF
                (byte) 0xAB,        // AB
                0x7C                // 7C
        };
        assertEquals("000F10FFAB7C", StringUtilities.encode(mixed));

        // Negative byte values are sign‑extended; the method should treat them as unsigned
        byte[] negatives = new byte[] {
                (byte) -128,        // 0x80
                (byte) -1           // 0xFF
        };
        assertEquals("80FF", StringUtilities.encode(negatives));

        // Null input should result in a NullPointerException (the implementation does not guard against null)
        try {
            StringUtilities.encode(null);
            fail("Expected NullPointerException when encoding a null byte array");
        } catch (NullPointerException expected) {
            // expected path – test passes
        }
    }
}
