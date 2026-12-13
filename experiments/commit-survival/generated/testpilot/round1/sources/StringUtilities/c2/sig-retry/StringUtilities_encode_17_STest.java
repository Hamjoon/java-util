package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_STest {

    @Test
    public void testEncode() {
        // Test a known byte sequence – the StringUtilities.encode method returns a
        // hexadecimal representation of the bytes (not Base64). The expected hex
        // string for the given data is "00010203040506070809".
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        String encoded = StringUtilities.encode(data);
        assertEquals("00010203040506070809", encoded);

        // Test that an empty array yields an empty string.
        byte[] empty = new byte[0];
        String encodedEmpty = StringUtilities.encode(empty);
        assertEquals("", encodedEmpty);
    }
}
