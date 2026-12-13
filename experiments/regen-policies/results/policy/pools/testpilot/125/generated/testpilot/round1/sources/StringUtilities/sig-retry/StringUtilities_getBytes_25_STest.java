package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_STest {

    @Test
    public void testGetBytes() throws Exception {
        // Normal conversion with a known encoding (UTF‑8)
        String sample = "café";
        byte[] expectedUtf8 = sample.getBytes("UTF-8");
        assertArrayEquals("UTF‑8 conversion should match",
                expectedUtf8,
                StringUtilities.getBytes(sample, "UTF-8"));

        // Normal conversion with another known encoding (ISO‑8859‑1)
        byte[] expectedIso = sample.getBytes("ISO-8859-1");
        assertArrayEquals("ISO‑8859‑1 conversion should match",
                expectedIso,
                StringUtilities.getBytes(sample, "ISO-8859-1"));

        // Null string should yield null result
        assertNull("Null input string should return null",
                StringUtilities.getBytes(null, "UTF-8"));

        // Unsupported encoding should be handled gracefully.
        // The current implementation throws IllegalArgumentException,
        // so we verify that this exception is thrown rather than expecting a null return.
        try {
            StringUtilities.getBytes(sample, "UNSUPPORTED-ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // Expected path – test passes
        }
    }
}
