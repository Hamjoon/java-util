package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getBytes_25_SBDUTest {

    @Test
    public void testGetBytes() {
        // 1. Normal encoding (UTF‑8) – verify bytes match Java's own conversion
        String original = "café"; // contains a non‑ASCII character
        byte[] expectedUtf8 = original.getBytes(StandardCharsets.UTF_8);
        byte[] actualUtf8 = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals("UTF‑8 bytes should match", expectedUtf8, actualUtf8);

        // 2. Null string should return null (no NPE)
        assertNull("Null input should produce null output", StringUtilities.getBytes(null, "UTF-8"));

        // 3. Unsupported encoding should be wrapped in IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // Verify the message mentions the problematic encoding
            assertThat(e.getMessage(), Matchers.containsString("UNSUPPORTED-ENCODING"));
        }
    }
}
