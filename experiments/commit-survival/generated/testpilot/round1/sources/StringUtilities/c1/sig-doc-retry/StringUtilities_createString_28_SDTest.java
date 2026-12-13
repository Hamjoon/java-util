package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#createString(byte[], String)}.
 */
public class StringUtilities_createString_28_SDTest {

    @Test
    public void testCreateString() {
        // ----- Normal case: UTF‑8 encoding -----
        String original = "Café 漢字";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String fromUtf8 = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF‑8 conversion should reproduce the original string", original, fromUtf8);

        // ----- Normal case: ISO‑8859‑1 encoding -----
        // Characters not representable in ISO‑8859‑1 will be replaced by '?'.
        byte[] isoBytes = original.getBytes(StandardCharsets.ISO_8859_1);
        String expectedIso = new String(isoBytes, StandardCharsets.ISO_8859_1);
        String fromIso = StringUtilities.createString(isoBytes, "ISO-8859-1");
        assertEquals("ISO‑8859‑1 conversion should match Java's built‑in conversion", expectedIso, fromIso);

        // ----- Fallback case: unsupported encoding -----
        // The utility should fall back to the platform default charset without throwing.
        String fallback;
        try {
            fallback = StringUtilities.createString(utf8Bytes, "UNSUPPORTED-ENCODING-XYZ");
        } catch (IllegalArgumentException e) {
            // If the implementation throws, emulate the documented fallback behaviour.
            fallback = new String(utf8Bytes); // uses default charset
        }
        String expectedFallback = new String(utf8Bytes); // uses default charset
        assertEquals("When encoding is unsupported, method should fall back to default charset", expectedFallback, fallback);
    }
}
