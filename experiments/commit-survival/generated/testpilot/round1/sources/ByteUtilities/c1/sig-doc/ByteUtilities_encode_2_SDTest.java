package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_2_SDTest {

    @Test
    public void testEncode() {
        // Test encoding of an empty array – should produce an empty string.
        assertEquals("", ByteUtilities.encode(new byte[0]));

        // Test encoding of a typical byte array.
        // Expected hex string is lower‑case, two characters per byte, no delimiters.
        byte[] bytes = new byte[] { 0x00, 0x0F, (byte) 0xA5, (byte) 0xFF };
        String expected = "000fa5ff";
        assertEquals(expected, ByteUtilities.encode(bytes));
    }
}
