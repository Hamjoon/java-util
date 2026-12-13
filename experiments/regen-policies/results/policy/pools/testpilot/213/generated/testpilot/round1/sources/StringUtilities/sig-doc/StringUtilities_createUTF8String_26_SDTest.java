package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#createUTF8String(byte[])}.
 */
public class StringUtilities_createUTF8String_26_SDTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Simple ASCII characters
        byte[] asciiBytes = "Hello, World!".getBytes(StandardCharsets.UTF_8);
        assertEquals("Hello, World!", StringUtilities.createUTF8String(asciiBytes));

        // 2. Multi‑byte UTF‑8 characters (Japanese)
        String japanese = "こんにちは世界"; // "Hello World" in Japanese
        byte[] japaneseBytes = japanese.getBytes(StandardCharsets.UTF_8);
        assertEquals(japanese, StringUtilities.createUTF8String(japaneseBytes));

        // 3. Empty byte array should yield an empty string
        byte[] empty = new byte[0];
        assertEquals("", StringUtilities.createUTF8String(empty));
    }
}
