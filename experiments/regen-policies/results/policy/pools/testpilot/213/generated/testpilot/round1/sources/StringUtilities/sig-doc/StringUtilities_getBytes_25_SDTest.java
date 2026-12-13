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

        // Edge case – unsupported encoding.  The implementation falls back to the platform default charset.
        String unsupportedEncoding = "THIS_ENCODING_DOES_NOT_EXIST";
        byte[] expectedDefault = text.getBytes(); // platform default charset
        byte[] actualDefault = StringUtilities.getBytes(text, unsupportedEncoding);
        assertArrayEquals("When encoding is unsupported, fallback to default charset", expectedDefault, actualDefault);
    }
}
