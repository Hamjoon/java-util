package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SDTest {

    @Test
    public void testEncode() {
        // Typical byte array – verify correct hex representation (uppercase, two chars per byte)
        byte[] data = new byte[] {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String expected = "000FA5FF";
        assertEquals("Hex encoding of typical byte array is incorrect", expected, StringUtilities.encode(data));

        // Empty array – should produce an empty string, not null or an exception
        byte[] empty = new byte[0];
        assertEquals("Encoding an empty byte array should return an empty string", "", StringUtilities.encode(empty));
    }
}
