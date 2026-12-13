package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_SBUTest {

    @Test
    public void testGetBytes() {
        // 1. Normal case – UTF‑8 encoding
        String original = "café"; // contains a non‑ASCII character
        byte[] expectedUtf8 = new byte[] {
                0x63, // c
                0x61, // a
                0x66, // f
                (byte)0xC3, (byte)0xA9 // é in UTF‑8
        };
        byte[] actualUtf8 = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals("UTF‑8 bytes should match the expected sequence", expectedUtf8, actualUtf8);

        // 2. Normal case – ISO‑8859‑1 encoding (same characters are representable)
        byte[] expectedIso = new byte[] {
                0x63, // c
                0x61, // a
                0x66, // f
                (byte)0xE9 // é in ISO‑8859‑1
        };
        byte[] actualIso = StringUtilities.getBytes(original, "ISO-8859-1");
        assertArrayEquals("ISO‑8859‑1 bytes should match the expected sequence", expectedIso, actualIso);

        // 3. Null input should return null (no NPE)
        assertNull("Null string should result in null byte array", StringUtilities.getBytes(null, "UTF-8"));

        // 4. Unsupported encoding should be wrapped in IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "THIS-ENCODING-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention the unsupported encoding",
                    e.getMessage().contains("THIS-ENCODING-DOES-NOT-EXIST"));
        }
    }
}
