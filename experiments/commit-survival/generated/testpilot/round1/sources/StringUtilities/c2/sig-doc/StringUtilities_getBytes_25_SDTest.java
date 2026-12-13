package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_SDTest {

    @Test
    public void testGetBytes() {
        // Normal case – UTF‑8 encoding
        String sample = "café"; // contains a non‑ASCII character
        byte[] expectedUtf8 = null;
        try {
            expectedUtf8 = sample.getBytes("UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            fail("UTF-8 should be supported on every JVM");
        }
        byte[] actualUtf8 = StringUtilities.getBytes(sample, "UTF-8");
        assertArrayEquals("UTF‑8 bytes must match", expectedUtf8, actualUtf8);

        // Normal case – ISO‑8859‑1 encoding
        byte[] expectedIso = null;
        try {
            expectedIso = sample.getBytes("ISO-8859-1");
        } catch (java.io.UnsupportedEncodingException e) {
            fail("ISO-8859-1 should be supported on every JVM");
        }
        byte[] actualIso = StringUtilities.getBytes(sample, "ISO-8859-1");
        assertArrayEquals("ISO‑8859‑1 bytes must match", expectedIso, actualIso);

        // Null string should return null (no NPE)
        assertNull("Null input string should yield null result",
                StringUtilities.getBytes(null, "UTF-8"));

        // Unsupported encoding must result in IllegalArgumentException
        try {
            StringUtilities.getBytes(sample, "UNSUPPORTED-ENCODING-XYZ");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException expected) {
            // expected path – optionally verify the message contains the bad encoding name
            assertTrue("Exception message should mention the encoding",
                    expected.getMessage().contains("UNSUPPORTED-ENCODING-XYZ"));
        }
    }
}
