package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_26_SBTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Null input should return null
        assertNull("Null byte array should produce null", StringUtilities.createUTF8String(null));

        // 2. Normal UTF‑8 round‑trip
        String original = "Cedar Software – 𝄞 🎉"; // contains spaces, dash, musical symbol, emoji
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String roundTrip = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("UTF‑8 round‑trip should reproduce the original string", original, roundTrip);

        // 3. Malformed UTF‑8 sequence should be replaced by the Unicode replacement character (U+FFFD)
        byte[] malformed = new byte[] { (byte)0x80, (byte)0xC0, (byte)0xFF };
        String decoded = StringUtilities.createUTF8String(malformed);
        // Each invalid start byte becomes a single replacement character
        String expected = "\uFFFD\uFFFD\uFFFD";
        assertEquals("Malformed bytes should be replaced with U+FFFD", expected, decoded);
    }
}
