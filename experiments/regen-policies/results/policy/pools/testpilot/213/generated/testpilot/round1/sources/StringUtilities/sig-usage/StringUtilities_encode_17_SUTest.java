package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SUTest {

    @Test
    public void testEncode() {
        // Typical data – includes leading zero, a mid‑range value and a negative byte (0xFF)
        byte[] data = new byte[] { (byte)0x00, (byte)0xAB, (byte)0xFF };
        String expected = "00ABFF";

        String actual = StringUtilities.encode(data);
        assertEquals("Hex encoding of the byte array should match the expected uppercase string",
                     expected, actual);

        // Empty array should yield an empty string, not null
        byte[] empty = new byte[0];
        assertEquals("Encoding an empty byte array should return an empty string",
                     "", StringUtilities.encode(empty));

        // Verify that the method does not modify the original array
        byte[] original = new byte[] { (byte)0x1A, (byte)0x2B };
        StringUtilities.encode(original);
        assertArrayEquals("Original array must remain unchanged after encoding",
                          new byte[] { (byte)0x1A, (byte)0x2B }, original);
    }
}
