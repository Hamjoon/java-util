package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBDUTest {

    @Test
    public void testEncode() {
        // Test a typical byte array containing positive and negative values.
        byte[] mixed = new byte[] {
                0x00,               // 0x00 -> "00"
                0x0F,               // 0x0F -> "0F"
                (byte) 0xF0,        // 0xF0 -> "F0"
                (byte) 0xFF,        // 0xFF -> "FF"
                (byte) 0x80         // 0x80 -> "80"
        };
        String expectedMixed = "000FF0FF80";
        assertEquals("Hex encoding of mixed byte array is incorrect", expectedMixed,
                StringUtilities.encode(mixed));

        // Test an empty array – should produce an empty string, not null.
        byte[] empty = new byte[0];
        assertEquals("Encoding an empty byte array should return an empty string",
                "", StringUtilities.encode(empty));
    }
}
