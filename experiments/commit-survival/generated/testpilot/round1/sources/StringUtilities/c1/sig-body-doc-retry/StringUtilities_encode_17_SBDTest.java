package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBDTest {

    @Test
    public void testEncode() {
        // Test empty array
        assertEquals("", StringUtilities.encode(new byte[]{}));

        // Single‑byte cases (uppercase hex expected)
        assertEquals("00", StringUtilities.encode(new byte[]{0x00}));
        assertEquals("0F", StringUtilities.encode(new byte[]{0x0F}));
        assertEquals("10", StringUtilities.encode(new byte[]{0x10}));
        assertEquals("FF", StringUtilities.encode(new byte[]{(byte)0xFF}));

        // Multiple‑byte case – uppercase hex expected
        byte[] multi = new byte[]{(byte)0xAB, (byte)0xCD, (byte)0xEF};
        assertEquals("ABCDEF", StringUtilities.encode(multi));

        // Mixed positive and negative values (uppercase hex)
        byte[] mixed = new byte[]{0x01, (byte)0x80, (byte)0x7F, (byte)0xFF};
        // 0x01 -> "01", 0x80 -> "80", 0x7F -> "7F", 0xFF -> "FF"
        assertEquals("01807FFF", StringUtilities.encode(mixed));
    }
}
