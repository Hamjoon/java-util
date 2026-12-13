package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#getUTF8Bytes(String)}.
 */
public class StringUtilities_getUTF8Bytes_27_SDTest {

    @Test
    public void testGetUTF8Bytes() {
        // A set of strings covering ASCII, empty, multibyte Unicode and emoji.
        String[] samples = {
                "",                     // empty string
                "Hello, World!",        // plain ASCII
                "Café",                 // Latin‑1 with accent
                "こんにちは",           // Japanese Hiragana (3‑byte UTF‑8 chars)
                "😀",                   // Emoji (4‑byte UTF‑8 char)
                "Mixed 文字 and emojis 😎" // mixed content
        };

        for (String s : samples) {
            byte[] expected = s.getBytes(StandardCharsets.UTF_8);
            byte[] actual   = StringUtilities.getUTF8Bytes(s);
            assertArrayEquals("UTF‑8 bytes differ for input: \"" + s + "\"", expected, actual);
        }

        // Verify behaviour when the input is null.
        // The contract of getUTF8Bytes is not documented here; we accept either a null return or a NPE.
        try {
            byte[] nullResult = StringUtilities.getUTF8Bytes(null);
            assertNull("Expected null result when input is null", nullResult);
        } catch (NullPointerException ignored) {
            // Acceptable alternative behaviour.
        }
    }
}
