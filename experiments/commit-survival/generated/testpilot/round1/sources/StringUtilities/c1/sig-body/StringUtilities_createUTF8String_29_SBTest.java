package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_29_SBTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Normal UTF‑8 string with ASCII and multibyte characters
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("The UTF‑8 conversion should be lossless", original, result);

        // 2. Empty byte array should yield an empty string
        assertEquals("Empty byte array must produce empty string",
                     "", StringUtilities.createUTF8String(new byte[0]));

        // 3. Null input should throw NullPointerException (consistent with StringUtilities.createString)
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
