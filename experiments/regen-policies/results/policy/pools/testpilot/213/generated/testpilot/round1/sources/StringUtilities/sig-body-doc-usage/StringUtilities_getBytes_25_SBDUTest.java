package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

public class StringUtilities_getBytes_25_SBDUTest {

    @Test
    public void testGetBytes() {
        // 1. Normal UTF‑8 conversion – includes a non‑ASCII character
        String original = "café";
        byte[] expectedUtf8 = original.getBytes(StandardCharsets.UTF_8);
        byte[] actualUtf8 = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals("UTF‑8 bytes should match Java's built‑in conversion", expectedUtf8, actualUtf8);

        // 2. Null string should return null (no NPE)
        assertNull("Null input string must return null", StringUtilities.getBytes(null, "UTF-8"));

        // 3. Unsupported encoding must be wrapped in IllegalArgumentException
        String unsupported = "ISO-FOO-1";
        try {
            StringUtilities.getBytes("test", unsupported);
            fail("Expected IllegalArgumentException for unsupported encoding: " + unsupported);
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention the unsupported encoding",
                    e.getMessage().contains("Encoding (" + unsupported + ")"));
        }
    }
}
