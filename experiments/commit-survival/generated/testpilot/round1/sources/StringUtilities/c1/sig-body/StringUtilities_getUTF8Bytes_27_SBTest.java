package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBTest {

    @Test
    public void testGetUTF8Bytes() {
        // ASCII characters
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("ASCII string should be encoded correctly", expectedAscii,
                StringUtilities.getUTF8Bytes(ascii));

        // Unicode characters (Japanese)
        String japanese = "こんにちは";
        byte[] expectedJapanese = japanese.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Japanese string should be encoded correctly", expectedJapanese,
                StringUtilities.getUTF8Bytes(japanese));

        // Emoji (4‑byte UTF‑8 sequence)
        String emoji = "😀";
        byte[] expectedEmoji = emoji.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Emoji should be encoded correctly", expectedEmoji,
                StringUtilities.getUTF8Bytes(emoji));

        // Empty string
        String empty = "";
        byte[] expectedEmpty = new byte[0];
        assertArrayEquals("Empty string should return empty byte array", expectedEmpty,
                StringUtilities.getUTF8Bytes(empty));

        // Null input should throw NullPointerException
        try {
            StringUtilities.getUTF8Bytes(null);
            fail("Expected NullPointerException when input string is null");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
