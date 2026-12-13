package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_SBDTest {

    @Test
    public void testGetBytes() {
        // 1. Normal conversion – UTF‑8
        String original = "café";
        byte[] expectedUtf8 = original.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] actualUtf8 = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals("UTF‑8 conversion should match Java's built‑in conversion", expectedUtf8, actualUtf8);

        // 2. Null input should return null (no NPE)
        assertNull("Null string should result in null byte array", StringUtilities.getBytes(null, "UTF-8"));

        // 3. Unsupported encoding should throw IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING-XYZ");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // Verify the message contains the problematic encoding name
            assertTrue("Exception message should mention the unsupported encoding",
                    e.getMessage().contains("UNSUPPORTED-ENCODING-XYZ"));
        }
    }
}
