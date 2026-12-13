package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_SDTest {

    @Test
    public void testGetBytes() throws Exception {
        // Normal case – supported encoding (UTF‑8)
        String text = "café";                     // contains a non‑ASCII character
        byte[] expectedUtf8 = text.getBytes("UTF-8");
        byte[] actualUtf8 = StringUtilities.getBytes(text, "UTF-8");
        assertArrayEquals("Bytes for UTF‑8 encoding must match", expectedUtf8, actualUtf8);

        // Edge case – unsupported encoding. The current implementation throws
        // IllegalArgumentException, so the test must verify that behaviour.
        String unsupportedEncoding = "THIS_ENCODING_DOES_NOT_EXIST";
        try {
            StringUtilities.getBytes(text, unsupportedEncoding);
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException expected) {
            // test passes – exception is the expected outcome
        }
    }
}
