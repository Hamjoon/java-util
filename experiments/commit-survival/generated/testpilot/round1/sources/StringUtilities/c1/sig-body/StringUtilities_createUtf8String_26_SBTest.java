package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUtf8String_26_SBTest {

    @Test
    public void testCreateUtf8String() {
        // Normal UTF‑8 string with ASCII and non‑ASCII characters
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String roundTrip = StringUtilities.createUtf8String(utf8Bytes);
        assertEquals("The UTF‑8 round‑trip should reproduce the original string", original, roundTrip);

        // Empty byte array should produce an empty string, not null
        String empty = StringUtilities.createUtf8String(new byte[0]);
        assertEquals("Empty byte array should result in empty string", "", empty);
    }
}
