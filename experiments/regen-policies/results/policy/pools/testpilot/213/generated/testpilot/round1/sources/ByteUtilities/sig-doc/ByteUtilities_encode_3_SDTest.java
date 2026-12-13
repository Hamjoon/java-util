package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_encode_3_SDTest {

    @Test
    public void testEncode() {
        // Test a typical non‑empty byte array
        byte[] data = new byte[] {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String encoded = ByteUtilities.encode(data);
        // The implementation uses hex digits; we compare case‑insensitively
        assertEquals("000fa5ff", encoded.toLowerCase());

        // Test an empty array – should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("", ByteUtilities.encode(empty));
    }
}
