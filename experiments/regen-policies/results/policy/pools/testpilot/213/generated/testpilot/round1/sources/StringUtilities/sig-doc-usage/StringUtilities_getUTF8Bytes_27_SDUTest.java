package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#getUTF8Bytes(String)}.
 */
public class StringUtilities_getUTF8Bytes_27_SDUTest {

    @Test
    public void testGetUTF8Bytes() {
        // Simple ASCII string
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] actualAscii = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("UTF‑8 bytes for ASCII string should match", expectedAscii, actualAscii);

        // String containing multibyte UTF‑8 characters (Japanese)
        String japanese = "こんにちは"; // "Hello" in Japanese
        byte[] expectedJapanese = japanese.getBytes(StandardCharsets.UTF_8);
        byte[] actualJapanese = StringUtilities.getUTF8Bytes(japanese);
        assertArrayEquals("UTF‑8 bytes for Japanese characters should match", expectedJapanese, actualJapanese);

        // String containing an emoji (requires surrogate pair handling)
        String emoji = "😀"; // Grinning face emoji
        byte[] expectedEmoji = emoji.getBytes(StandardCharsets.UTF_8);
        byte[] actualEmoji = StringUtilities.getUTF8Bytes(emoji);
        assertArrayEquals("UTF‑8 bytes for emoji should match", expectedEmoji, actualEmoji);

        // Null input – the contract of StringUtilities.getUTF8Bytes is to return null for null input
        assertNull("UTF‑8 bytes for null input should be null", StringUtilities.getUTF8Bytes(null));
    }
}
