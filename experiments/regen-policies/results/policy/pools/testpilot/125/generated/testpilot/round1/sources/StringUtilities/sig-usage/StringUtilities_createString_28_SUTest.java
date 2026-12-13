package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.UnsupportedEncodingException;

public class StringUtilities_createString_28_SUTest {

    @Test
    public void testCreateString() throws UnsupportedEncodingException {
        // ----- UTF‑8 round‑trip -----
        String originalUtf8 = "Hello, 世界";                     // contains ASCII and non‑ASCII chars
        byte[] utf8Bytes = originalUtf8.getBytes("UTF-8");
        String roundTripUtf8 = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF‑8 round‑trip should reproduce the original string", originalUtf8, roundTripUtf8);

        // ----- ISO‑8859‑1 round‑trip -----
        // Characters not representable in ISO‑8859‑1 become '?' (0x3F) when encoded.
        String originalIso = "Hello, World!";                  // pure ASCII, safe for ISO‑8859‑1
        byte[] isoBytes = originalIso.getBytes("ISO-8859-1");
        String roundTripIso = StringUtilities.createString(isoBytes, "ISO-8859-1");
        assertEquals("ISO‑8859‑1 round‑trip should reproduce the original ASCII string",
                     originalIso, roundTripIso);

        // ----- Mixed characters with ISO‑8859‑1 (lossy conversion) -----
        String mixed = "Café €";                               // 'é' is representable, '€' is not
        byte[] mixedBytes = mixed.getBytes("ISO-8859-1");
        String mixedResult = StringUtilities.createString(mixedBytes, "ISO-8859-1");
        // Java's standard conversion does the same lossiness, so compare against it.
        assertEquals("Lossy ISO‑8859‑1 conversion should match Java's behaviour",
                     new String(mixedBytes, "ISO-8859-1"), mixedResult);

        // ----- Unsupported encoding handling -----
        try {
            StringUtilities.createString(utf8Bytes, "UNSUPPORTED-ENCODING");
            fail("Expected UnsupportedEncodingException for an unknown charset");
        } catch (UnsupportedEncodingException e) {
            // Expected path – test passes.
            assertTrue(e.getMessage().contains("UNSUPPORTED-ENCODING"));
        }

        // ----- Null byte array handling (should return null) -----
        String nullResult = StringUtilities.createString(null, "UTF-8");
        assertNull("Passing a null byte array should return null", nullResult);
    }
}
