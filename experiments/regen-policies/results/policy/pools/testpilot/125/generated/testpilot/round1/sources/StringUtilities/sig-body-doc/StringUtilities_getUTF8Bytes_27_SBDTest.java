package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBDTest {

    @Test
    public void testGetUTF8Bytes() {
        // Simple ASCII string
        String ascii = "Hello";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("ASCII string should be encoded correctly",
                expectedAscii, StringUtilities.getUTF8Bytes(ascii));

        // String containing multibyte characters (accented and emoji)
        String mixed = "Café 🎉";
        byte[] expectedMixed = mixed.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("String with multibyte characters should be encoded correctly",
                expectedMixed, StringUtilities.getUTF8Bytes(mixed));

        // Null input should result in a NullPointerException (consistent with String#getBytes)
        try {
            StringUtilities.getUTF8Bytes(null);
            fail("Expected NullPointerException when input string is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
