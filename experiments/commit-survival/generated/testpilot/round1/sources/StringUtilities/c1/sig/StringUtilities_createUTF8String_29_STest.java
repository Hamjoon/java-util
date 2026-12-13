package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_29_STest {

    @Test
    public void testCreateUTF8String() {
        // Normal UTF‑8 string with ASCII and multibyte characters
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("The UTF‑8 conversion should preserve all characters", original, result);

        // Empty byte array should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("Empty byte array must yield empty string", "", StringUtilities.createUTF8String(empty));

        // Null input should throw NullPointerException (consistent with new String(null, …) behavior)
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
