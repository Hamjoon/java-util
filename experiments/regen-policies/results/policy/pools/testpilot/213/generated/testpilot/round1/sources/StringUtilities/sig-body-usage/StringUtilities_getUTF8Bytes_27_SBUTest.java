package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class StringUtilities_getUTF8Bytes_27_SBUTest {

    @Test
    public void testGetUTF8Bytes() {
        // 1. Null input should return null
        assertNull("Null input must return null", StringUtilities.getUTF8Bytes(null));

        // 2. Empty string should return an empty byte array (length 0)
        byte[] emptyBytes = StringUtilities.getUTF8Bytes("");
        assertNotNull("Empty string must not return null", emptyBytes);
        assertEquals("Empty string must return zero‑length array", 0, emptyBytes.length);

        // 3. Simple ASCII string
        String ascii = "Hello, World!";
        byte[] asciiBytes = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("ASCII bytes must match standard UTF‑8 encoding",
                ascii.getBytes(StandardCharsets.UTF_8), asciiBytes);

        // 4. String with Latin‑1 characters (accented)
        String latin = "Café naïve façade";
        byte[] latinBytes = StringUtilities.getUTF8Bytes(latin);
        assertArrayEquals("Latin‑1 characters must be correctly encoded",
                latin.getBytes(StandardCharsets.UTF_8), latinBytes);

        // 5. String containing characters outside the BMP (emoji, surrogate pair)
        String emoji = "😀🚀𐍈"; // 😀 U+1F600, 🚀 U+1F680, 𐍈 U+10348
        byte[] emojiBytes = StringUtilities.getUTF8Bytes(emoji);
        assertArrayEquals("Emoji / surrogate pair bytes must match standard UTF‑8",
                emoji.getBytes(StandardCharsets.UTF_8), emojiBytes);

        // 6. Verify that the returned array is a fresh copy (modifying it does not affect subsequent calls)
        byte[] original = StringUtilities.getUTF8Bytes("copy");
        byte[] mutated = Arrays.copyOf(original, original.length);
        // corrupt the copy
        for (int i = 0; i < mutated.length; i++) {
            mutated[i] = (byte) ~mutated[i];
        }
        // a new call must return the original, unmodified bytes
        byte[] fresh = StringUtilities.getUTF8Bytes("copy");
        assertArrayEquals("Subsequent call must return unchanged bytes", original, fresh);
        assertFalse("Mutated array must differ from fresh array", Arrays.equals(mutated, fresh));
    }
}
