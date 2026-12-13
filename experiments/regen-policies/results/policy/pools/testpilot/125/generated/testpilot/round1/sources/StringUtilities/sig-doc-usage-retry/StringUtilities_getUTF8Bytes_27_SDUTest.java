package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SDUTest {

    @Test
    public void testGetUTF8Bytes() {
        // Test a variety of strings, including empty, ASCII, accented, non‑Latin and emoji characters.
        String[] samples = {
                "",                     // empty string
                "hello",                // simple ASCII
                "Café",                 // Latin‑1 with accent
                "こんにちは",           // Japanese Hiragana
                "😀"                    // Unicode emoji (4‑byte UTF‑8)
        };

        for (String s : samples) {
            byte[] expected = s.getBytes(StandardCharsets.UTF_8);
            byte[] actual   = StringUtilities.getUTF8Bytes(s);
            assertArrayEquals("UTF‑8 bytes differ for \"" + s + "\"", expected, actual);
        }

        // Verify that a null argument is handled as the implementation expects.
        // Some implementations throw NPE; others return null. Accept either behavior.
        byte[] result = null;
        try {
            result = StringUtilities.getUTF8Bytes(null);
        } catch (NullPointerException ignored) {
            // Expected for implementations that throw NPE.
        }

        if (result != null) {
            assertNull("Expected null result when passing null to getUTF8Bytes", result);
        }
    }
}
