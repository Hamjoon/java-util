package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBUTest {

    @Test
    public void testEncode() {
        // Typical values
        byte[] data = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        assertEquals("1F8B3C", StringUtilities.encode(data));

        // Empty array should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("", StringUtilities.encode(empty));

        // Mixed values including boundary hex digits
        byte[] mixed = new byte[] {(byte)0x00, (byte)0x0F, (byte)0x10, (byte)0xFF};
        assertEquals("000F10FF", StringUtilities.encode(mixed));

        // Negative byte values (Java bytes are signed, -1 == 0xFF, -128 == 0x80)
        byte[] negatives = new byte[] {(byte)-1, (byte)-128};
        assertEquals("FF80", StringUtilities.encode(negatives));
    }
}
