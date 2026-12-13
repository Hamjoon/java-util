package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUtf8String_26_STest {

    @Test
    public void testCreateUtf8String() {
        // Simple ASCII string
        byte[] ascii = "Hello World".getBytes(StandardCharsets.UTF_8);
        assertEquals("Hello World", StringUtilities.createUtf8String(ascii));

        // String containing multibyte Unicode characters
        String unicode = "こんにちは世界 🌍";
        byte[] utf8 = unicode.getBytes(StandardCharsets.UTF_8);
        assertEquals(unicode, StringUtilities.createUtf8String(utf8));

        // Empty byte array should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("", StringUtilities.createUtf8String(empty));

        // Malformed UTF‑8 sequence (lone continuation bytes) – should be replaced by the Unicode replacement character
        byte[] malformed = new byte[] {(byte) 0x80, (byte) 0x80};
        String malformedResult = StringUtilities.createUtf8String(malformed);
        assertEquals("\uFFFD\uFFFD", malformedResult);
    }
}
