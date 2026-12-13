package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SDTest {

    @Test
    public void testDecode() {
        // Normal decoding – mixed case hex digits
        byte[] expected1 = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        assertArrayEquals("Decoding \"1F8B3C\" should produce {0x1F,0x8B,0x3C}",
                expected1, ByteUtilities.decode("1F8B3C"));

        // All‑FF case – verifies sign extension handling
        byte[] expected2 = new byte[] { (byte)0xFF, (byte)0xFF };
        assertArrayEquals("Decoding \"FFFF\" should produce {-1,-1}",
                expected2, ByteUtilities.decode("FFFF"));

        // Empty string – should return an empty array, not null
        byte[] empty = ByteUtilities.decode("");
        assertNotNull("Decoding an empty string must not return null", empty);
        assertEquals("Empty string should yield array of length 0", 0, empty.length);

        // Odd length – must return null
        assertNull("Odd‑length input should return null", ByteUtilities.decode("1"));
        assertNull("Odd‑length input should return null", ByteUtilities.decode("ABC"));

        // Invalid characters – the current implementation treats non‑hex digits as -1,
        // which results in the high‑nibble being 0xF. Verify that behaviour.
        byte[] expectedInvalid1 = new byte[] { (byte)0xF1 }; // "G1" → (-1 << 4) + 1 = 0xF1
        assertArrayEquals("Decoding \"G1\" should produce {0xF1}",
                expectedInvalid1, ByteUtilities.decode("G1"));

        byte[] expectedInvalid2 = new byte[] { (byte)0x12, (byte)0xF4 }; // "12Z4"
        assertArrayEquals("Decoding \"12Z4\" should produce {0x12,0xF4}",
                expectedInvalid2, ByteUtilities.decode("12Z4"));

        // Null input – should throw NullPointerException
        try {
            ByteUtilities.decode(null);
            fail("Calling decode(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
