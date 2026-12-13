package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SDTest {

    @Test
    public void testEncode() {
        // Empty array should produce an empty string
        assertEquals("", StringUtilities.encode(new byte[0]));

        // Known byte values – verify correct upper‑case hex representation
        byte[] data = new byte[]{
                0x00, 0x01, 0x02, 0x0F, 0x10, (byte) 0xFF, (byte) 0xAB
        };
        // StringUtilities.encode returns upper‑case hex, so the expected value must match that.
        String expected = "0001020F10FFAB";
        String actual = StringUtilities.encode(data);
        assertEquals(expected, actual);

        // The result length must be exactly twice the input length
        assertEquals(data.length * 2, actual.length());

        // Null input should throw a NullPointerException (as per typical contract)
        try {
            StringUtilities.encode(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
