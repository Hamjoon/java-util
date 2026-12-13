package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUtf8String_26_SDTest {

    @Test
    public void testCreateUtf8String() {
        // Verify conversion of a typical string containing ASCII, CJK, and emoji characters.
        String original = "Hello, 世界 🌍!";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String fromUtility = StringUtilities.createUtf8String(utf8Bytes);
        assertEquals("UTF‑8 conversion should preserve all characters", original, fromUtility);

        // Verify that an empty byte array yields an empty string.
        byte[] empty = new byte[0];
        assertEquals("Empty byte array should produce empty string", "", StringUtilities.createUtf8String(empty));

        // Verify that the method never returns null for a non‑null input.
        assertNotNull("Result should not be null for non‑null input", StringUtilities.createUtf8String(utf8Bytes));
    }
}
