package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBTest {

    @Test
    public void testGetUTF8Bytes() {
        // ASCII characters
        String ascii = "Hello";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("ASCII string should be encoded correctly", expectedAscii,
                StringUtilities.getUTF8Bytes(ascii));

        // String with Latin-1 supplement characters
        String latin = "Café";
        byte[] expectedLatin = latin.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Latin-1 characters should be encoded correctly", expectedLatin,
                StringUtilities.getUTF8Bytes(latin));

        // Emoji (4‑byte UTF‑8 sequence)
        String emoji = "😀";
        byte[] expectedEmoji = emoji.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Emoji should be encoded as 4‑byte UTF‑8 sequence", expectedEmoji,
                StringUtilities.getUTF8Bytes(emoji));

        // Empty string
        assertArrayEquals("Empty string should return empty byte array",
                new byte[0], StringUtilities.getUTF8Bytes(""));

        // Null input should throw NullPointerException
        try {
            StringUtilities.getUTF8Bytes(null);
            fail("Expected NullPointerException when input string is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
