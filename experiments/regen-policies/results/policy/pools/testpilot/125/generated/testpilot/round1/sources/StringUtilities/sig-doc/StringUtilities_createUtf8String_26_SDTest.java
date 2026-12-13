package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#createUtf8String(byte[])}.
 */
public class StringUtilities_createUtf8String_26_SDTest {

    @Test
    public void testCreateUtf8String() {
        // Regular UTF‑8 string with ASCII and multibyte characters
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUtf8String(utf8Bytes);
        assertEquals("The UTF‑8 conversion should reproduce the original string", original, result);

        // Empty byte array should yield an empty string, not null
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.createUtf8String(empty);
        assertEquals("Empty byte array should produce an empty string", "", emptyResult);
    }
}
