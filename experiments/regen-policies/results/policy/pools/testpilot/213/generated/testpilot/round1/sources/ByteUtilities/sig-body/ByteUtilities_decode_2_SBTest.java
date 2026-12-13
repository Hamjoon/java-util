package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_2_SBTest {

    @Test
    public void testDecode() {
        // 1. Normal even‑length hex string
        byte[] expected = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0x2C };
        assertArrayEquals("Valid hex string should decode correctly",
                expected,
                ByteUtilities.decode("0A1B2C"));

        // 2. Empty string – should return an empty (non‑null) array
        byte[] empty = ByteUtilities.decode("");
        assertNotNull("Empty string should not return null", empty);
        assertEquals("Empty string should return array of length 0", 0, empty.length);

        // 3. Odd length – must return null
        assertNull("Odd length string must return null", ByteUtilities.decode("ABC"));

        // 4. Invalid characters – must return null
        assertNull("String with non‑hex characters must return null", ByteUtilities.decode("GG"));
        assertNull("String with mixed valid/invalid chars must return null", ByteUtilities.decode("0G"));
    }
}
