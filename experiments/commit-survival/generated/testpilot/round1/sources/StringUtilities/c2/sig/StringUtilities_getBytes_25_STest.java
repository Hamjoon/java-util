package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_STest {

    @Test
    public void testGetBytes() throws Exception {
        // Normal case: verify that the utility method returns the same bytes as String#getBytes(encoding)
        String original = "café"; // contains a non‑ASCII character
        byte[] expected = original.getBytes("UTF-8");
        byte[] actual = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals("Byte arrays should match for UTF‑8 encoding", expected, actual);

        // Edge case: null string should result in a null byte array
        assertNull("Null input string should return null", StringUtilities.getBytes(null, "UTF-8"));

        // Edge case: unsupported encoding should throw an IllegalArgumentException (as per the library contract)
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED_ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException expectedException) {
            // Expected path – test passes
        }
    }
}
