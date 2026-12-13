package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUtf8String_26_STest {

    @Test
    public void testCreateUtf8String() {
        // Normal UTF‑8 string
        String original = "Hello, 世界";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUtf8String(bytes);
        assertEquals("The UTF‑8 conversion should reproduce the original string", original, result);

        // Empty byte array should yield an empty string
        assertEquals("Empty byte array should produce empty string", "", StringUtilities.createUtf8String(new byte[0]));

        // Null input should return null (the current implementation does not throw NPE)
        assertNull("Null byte array should produce null result", StringUtilities.createUtf8String(null));
    }
}
