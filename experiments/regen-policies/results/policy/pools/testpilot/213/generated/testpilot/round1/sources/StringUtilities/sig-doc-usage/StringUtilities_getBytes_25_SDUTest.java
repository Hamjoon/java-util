package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_SDUTest {

    @Test
    public void testGetBytes() throws Exception {
        // Normal UTF‑8 encoding
        String text = "Café";
        byte[] expectedUtf8 = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] actualUtf8 = StringUtilities.getBytes(text, "UTF-8");
        assertArrayEquals(expectedUtf8, actualUtf8);

        // ISO‑8859‑1 encoding
        byte[] expectedIso = text.getBytes("ISO-8859-1");
        byte[] actualIso = StringUtilities.getBytes(text, "ISO-8859-1");
        assertArrayEquals(expectedIso, actualIso);

        // Null string should return null
        assertNull(StringUtilities.getBytes(null, "UTF-8"));

        // Unsupported encoding should result in IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
