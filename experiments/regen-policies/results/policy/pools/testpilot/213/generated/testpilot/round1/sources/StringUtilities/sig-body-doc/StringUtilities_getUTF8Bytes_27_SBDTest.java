package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBDTest {

    @Test
    public void testGetUTF8Bytes() {
        // Null input should return null
        assertNull("Null input must return null", StringUtilities.getUTF8Bytes(null));

        // Simple ASCII string
        String ascii = "Hello World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] actualAscii = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("ASCII conversion mismatch", expectedAscii, actualAscii);
        // Ensure a new array is returned (not the same reference)
        assertNotSame("Returned array should be a new instance", expectedAscii, actualAscii);

        // String containing non‑ASCII characters (accented and emoji)
        String unicode = "Café 😊";
        byte[] expectedUnicode = unicode.getBytes(StandardCharsets.UTF_8);
        byte[] actualUnicode = StringUtilities.getUTF8Bytes(unicode);
        assertArrayEquals("Unicode conversion mismatch", expectedUnicode, actualUnicode);
    }
}
