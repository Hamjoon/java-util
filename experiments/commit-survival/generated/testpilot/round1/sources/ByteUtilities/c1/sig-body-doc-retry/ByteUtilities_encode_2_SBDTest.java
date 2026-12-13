package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SBDTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Typical values – verify upper‑case hex output (ByteUtilities.encode returns upper‑case)
        byte[] mixed = new byte[] {0x00, 0x0F, 0x10, (byte) 0xAB, (byte) 0xFF};
        // Expected: "00" "0F" "10" "AB" "FF" → "000F10ABFF"
        assertEquals("000F10ABFF", ByteUtilities.encode(mixed));

        // Negative byte values are treated as unsigned when converting to hex
        byte[] negatives = new byte[] {(byte) -128, (byte) -1}; // 0x80 and 0xFF
        assertEquals("80FF", ByteUtilities.encode(negatives));

        // Null input should throw NullPointerException
        try {
            ByteUtilities.encode(null);
            fail("Expected NullPointerException when encoding a null array");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
