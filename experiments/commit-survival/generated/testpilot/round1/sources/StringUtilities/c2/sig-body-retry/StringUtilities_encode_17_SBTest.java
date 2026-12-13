package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBTest {

    @Test
    public void testEncode() {
        // Test a typical non‑empty byte array
        byte[] data = new byte[] { 0x00, 0x0F, 0x10, (byte) 0xFF };
        // Expected hex string (upper‑case) – each byte becomes two hex digits
        String expected = "000F10FF";
        assertEquals("Encoding of mixed byte values failed", expected, StringUtilities.encode(data));

        // Test an empty array – should produce an empty string, not null or exception
        byte[] empty = new byte[0];
        assertEquals("Encoding of empty array should be empty string", "", StringUtilities.encode(empty));
    }
}
