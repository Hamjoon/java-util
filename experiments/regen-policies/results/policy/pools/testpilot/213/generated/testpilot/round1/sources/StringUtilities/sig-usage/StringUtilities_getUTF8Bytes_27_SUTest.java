package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#getUTF8Bytes(String)}.
 */
public class StringUtilities_getUTF8Bytes_27_SUTest {

    @Test
    public void testGetUTF8Bytes() {
        // 1. Simple ASCII string – compare with JDK's UTF‑8 conversion.
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] actualAscii = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("ASCII string should be encoded to the same UTF‑8 bytes", expectedAscii, actualAscii);

        // 2. String containing non‑ASCII characters (accented and emoji).
        String unicode = "Café 😊";
        byte[] expectedUnicode = unicode.getBytes(StandardCharsets.UTF_8);
        byte[] actualUnicode = StringUtilities.getUTF8Bytes(unicode);
        assertArrayEquals("Unicode string should be encoded to the same UTF‑8 bytes", expectedUnicode, actualUnicode);

        // 3. Verify that each invocation returns a fresh array (no shared mutable state).
        byte[] firstCall = StringUtilities.getUTF8Bytes(ascii);
        byte[] secondCall = StringUtilities.getUTF8Bytes(ascii);
        assertNotSame("Each call must return a new byte[] instance", firstCall, secondCall);
        // Mutate the first array and ensure the second remains unchanged.
        firstCall[0] = (byte) 0xFF;
        assertNotEquals("Mutating the first returned array must not affect the second", firstCall[0], secondCall[0]);

        // 4. Null handling – the contract is not documented, so accept either null return or NPE.
        try {
            byte[] nullResult = StringUtilities.getUTF8Bytes(null);
            assertNull("When input is null, the method should return null", nullResult);
        } catch (NullPointerException ignored) {
            // Acceptable behavior if the implementation throws NPE for null input.
        }
    }
}
