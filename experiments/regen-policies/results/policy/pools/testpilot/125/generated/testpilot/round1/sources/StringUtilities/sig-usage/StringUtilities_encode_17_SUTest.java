package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SUTest {

    @Test
    public void testEncode() {
        // Typical case – three bytes
        byte[] data = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        assertEquals("1F8B3C", StringUtilities.encode(data));

        // Empty array should produce an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Mixed signed/unsigned values, including negative bytes (0xFF)
        byte[] mixed = new byte[] { (byte)0x00, (byte)0x7F, (byte)0x80, (byte)0xFF };
        assertEquals("007F80FF", StringUtilities.encode(mixed));

        // Single byte edge cases
        assertEquals("00", StringUtilities.encode(new byte[] { (byte)0x00 }));
        assertEquals("FF", StringUtilities.encode(new byte[] { (byte)0xFF }));
    }
}
