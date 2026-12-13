package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class StringUtilities_getBytes_25_SDTest {

    @Test
    public void testGetBytes() {
        // Normal case – UTF‑8 encoding
        String original = "café \u00A9"; // includes a non‑ASCII character and the copyright sign
        byte[] expectedUtf8 = original.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] actualUtf8 = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals("UTF‑8 bytes should match the JDK implementation", expectedUtf8, actualUtf8);

        // Null string should return null (the implementation mirrors String#getBytes behaviour)
        assertNull("Null input should produce null output", StringUtilities.getBytes(null, "UTF-8"));

        // Unsupported encoding should be wrapped in an IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // expected – verify the cause is an UnsupportedEncodingException
            assertTrue("Cause should be UnsupportedEncodingException",
                    e.getCause() instanceof java.io.UnsupportedEncodingException);
        }
    }
}
