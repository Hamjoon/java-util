package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SDTest {

    @Test
    public void testEncode() {
        // Normal case: mixed values
        byte[] mixed = new byte[] {0x00, 0x0F, (byte)0xA5, (byte)0xFF};
        String mixedHex = StringUtilities.encode(mixed);
        assertEquals("000FA5FF", mixedHex);

        // Empty array should yield an empty string (not null)
        byte[] empty = new byte[0];
        String emptyHex = StringUtilities.encode(empty);
        assertEquals("", emptyHex);

        // Single byte values
        assertEquals("00", StringUtilities.encode(new byte[] {0x00}));
        assertEquals("7F", StringUtilities.encode(new byte[] {0x7F}));
        assertEquals("80", StringUtilities.encode(new byte[] {(byte)0x80}));
        assertEquals("FF", StringUtilities.encode(new byte[] {(byte)0xFF}));
    }

    @Test(expected = NullPointerException.class)
    public void testEncodeNull() {
        // Null input should throw NullPointerException (defensive check)
        StringUtilities.encode(null);
    }
}
