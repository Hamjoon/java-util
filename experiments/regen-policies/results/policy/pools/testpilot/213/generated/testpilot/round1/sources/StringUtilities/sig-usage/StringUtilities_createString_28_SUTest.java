package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createString_28_SUTest {

    @Test
    public void testCreateString() {
        // A string containing characters that are encoded differently in UTF‑8 and ISO‑8859‑1
        String original = "café";

        // UTF‑8 round‑trip
        byte[] utf8Bytes = StringUtilities.getBytes(original, "UTF-8");
        String fromUtf8 = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF‑8 conversion failed", original, fromUtf8);

        // ISO‑8859‑1 round‑trip
        byte[] isoBytes = StringUtilities.getBytes(original, "ISO-8859-1");
        String fromIso = StringUtilities.createString(isoBytes, "ISO-8859-1");
        assertEquals("ISO‑8859‑1 conversion failed", original, fromIso);

        // Empty byte array should yield an empty string (regardless of encoding)
        byte[] empty = new byte[0];
        assertEquals("Empty byte array did not produce empty string",
                     "", StringUtilities.createString(empty, "UTF-8"));

        // Invalid encoding should result in an exception (IllegalArgumentException or
        // UnsupportedEncodingException wrapped in a RuntimeException). The exact type
        // depends on the implementation, so we accept any exception.
        try {
            StringUtilities.createString(utf8Bytes, "THIS-ENCODING-DOES-NOT-EXIST");
            fail("Expected an exception for an unsupported encoding");
        } catch (Exception ignored) {
            // Expected path – test passes
        }
    }
}
