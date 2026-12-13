package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SDUTest {

    @Test
    public void testEncode() {
        // Test a typical byte array with mixed values, including negative bytes.
        byte[] data = new byte[] { (byte)0x00, (byte)0x0F, (byte)0xA5, (byte)0xFF };
        String expected = "000FA5FF";
        assertEquals("Hex encoding of mixed byte values failed", expected, StringUtilities.encode(data));

        // Test an empty byte array – should produce an empty string, not null.
        byte[] empty = new byte[0];
        assertEquals("Hex encoding of empty array should be empty string", "", StringUtilities.encode(empty));

        // Test a single-byte array to verify two‑character output.
        byte[] single = new byte[] { (byte)0x7B };
        assertEquals("Hex encoding of single byte failed", "7B", StringUtilities.encode(single));

        // Test that leading zeros are preserved in the output.
        byte[] leadingZeros = new byte[] { (byte)0x01, (byte)0x02 };
        assertEquals("Hex encoding should preserve leading zeros", "0102", StringUtilities.encode(leadingZeros));
    }
}
