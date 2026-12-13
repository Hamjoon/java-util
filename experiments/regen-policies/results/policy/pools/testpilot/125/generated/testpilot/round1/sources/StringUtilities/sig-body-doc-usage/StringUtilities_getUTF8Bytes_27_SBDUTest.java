package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBDUTest {

    @Test
    public void testGetUTF8Bytes() {
        // ASCII only string
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] actualAscii = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("UTF‑8 bytes for ASCII string should match", expectedAscii, actualAscii);

        // String containing multi‑byte UTF‑8 characters
        String multiByte = "こんにちは世界 🌍"; // Japanese greeting + Earth emoji
        byte[] expectedMulti = multiByte.getBytes(StandardCharsets.UTF_8);
        byte[] actualMulti = StringUtilities.getUTF8Bytes(multiByte);
        assertArrayEquals("UTF‑8 bytes for multi‑byte string should match", expectedMulti, actualMulti);

        // Empty string should yield an empty byte array
        assertArrayEquals("Empty string should produce empty byte array",
                new byte[0], StringUtilities.getUTF8Bytes(""));

        // Null argument should result in NullPointerException (consistent with String#getBytes)
        try {
            StringUtilities.getUTF8Bytes(null);
            fail("Expected NullPointerException when passing null to getUTF8Bytes");
        } catch (NullPointerException expected) {
            // Expected path – test passes
        }
    }
}
