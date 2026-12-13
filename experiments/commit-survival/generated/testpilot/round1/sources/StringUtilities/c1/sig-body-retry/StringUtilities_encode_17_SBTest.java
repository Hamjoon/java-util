package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBTest {

    @Test
    public void testEncode() {
        // Test a typical mixed byte array
        byte[] mixed = new byte[] {0x00, 0x0F, 0x10, (byte)0xAB, (byte)0xFF};
        // StringUtilities.encode returns uppercase hex digits
        String expectedMixed = "000F10ABFF";
        assertEquals("Encoding of mixed byte array failed", expectedMixed, StringUtilities.encode(mixed));

        // Test an empty array – should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("Encoding of empty byte array should be empty string", "", StringUtilities.encode(empty));

        // Test boundary values (min and max signed byte values)
        byte[] boundaries = new byte[] {(byte)0x80, (byte)0x7F};
        // 0x80 -> "80", 0x7F -> "7F"
        String expectedBoundaries = "807F";
        assertEquals("Encoding of boundary byte values failed", expectedBoundaries, StringUtilities.encode(boundaries));
    }
}
