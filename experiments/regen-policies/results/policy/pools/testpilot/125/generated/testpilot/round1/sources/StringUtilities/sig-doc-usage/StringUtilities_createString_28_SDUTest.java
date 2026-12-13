package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_SDUTest {

    @Test
    public void testCreateString() {
        // Test with UTF‑8 encoding and a string containing both ASCII and non‑ASCII characters
        String originalUtf8 = "Hello, 世界!";
        byte[] utf8Bytes = originalUtf8.getBytes(StandardCharsets.UTF_8);
        String resultUtf8 = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF‑8 conversion should preserve the original string", originalUtf8, resultUtf8);

        // Test with ISO‑8859‑1 encoding and a pure ASCII string
        String originalIso = "Simple ASCII text 123";
        byte[] isoBytes = originalIso.getBytes(StandardCharsets.ISO_8859_1);
        String resultIso = StringUtilities.createString(isoBytes, "ISO-8859-1");
        assertEquals("ISO‑8859‑1 conversion should preserve the original string", originalIso, resultIso);

        // Test with an empty byte array – should return an empty string regardless of encoding
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.createString(empty, "UTF-8");
        assertEquals("Empty byte array should produce empty string", "", emptyResult);
    }
}
