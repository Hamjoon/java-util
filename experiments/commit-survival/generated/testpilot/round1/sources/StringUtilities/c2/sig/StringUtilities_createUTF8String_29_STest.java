package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#createUTF8String(byte[])}.
 */
public class StringUtilities_createUTF8String_29_STest {

    @Test
    public void testCreateUTF8String() {
        // A string containing ASCII, CJK characters and an emoji (requires 4‑byte UTF‑8)
        String original = "Hello, 世界 🌍";

        // Encode the string using UTF‑8 to obtain the reference byte array
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);

        // Exercise the method under test
        String result = StringUtilities.createUTF8String(utf8Bytes);

        // Verify that the round‑trip conversion yields the original string
        assertEquals("The UTF‑8 round‑trip should reproduce the original string", original, result);

        // Additional edge case: empty byte array should produce an empty string
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.createUTF8String(empty);
        assertEquals("Empty byte array should result in an empty string", "", emptyResult);
    }
}
