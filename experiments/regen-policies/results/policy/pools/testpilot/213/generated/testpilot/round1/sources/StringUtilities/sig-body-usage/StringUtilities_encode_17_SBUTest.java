package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBUTest {

    @Test
    public void testEncode() {
        // Standard positive bytes
        byte[] data = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        assertEquals("1F8B3C", StringUtilities.encode(data));

        // Empty array should yield an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Include negative (signed) byte values – they should be treated as unsigned hex values
        byte[] mixed = new byte[] { (byte)0xFF, (byte)0x00, (byte)0xAB };
        assertEquals("FF00AB", StringUtilities.encode(mixed));

        // Null argument should throw NullPointerException
        try {
            StringUtilities.encode(null);
            fail("Expected NullPointerException when encoding a null byte array");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
