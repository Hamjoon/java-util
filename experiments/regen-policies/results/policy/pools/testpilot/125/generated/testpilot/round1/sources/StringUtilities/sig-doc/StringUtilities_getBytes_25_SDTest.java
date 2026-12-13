package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_getBytes_25_SDTest {

    @Test
    public void testGetBytes() throws Exception {
        // Test with UTF‑8 – includes multibyte characters
        String utf8String = "Hello, 世界";
        String utf8Encoding = "UTF-8";
        byte[] expectedUtf8 = utf8String.getBytes(utf8Encoding);
        byte[] actualUtf8 = StringUtilities.getBytes(utf8String, utf8Encoding);
        assertArrayEquals("UTF‑8 conversion should match Java's getBytes", expectedUtf8, actualUtf8);

        // Test with ISO‑8859‑1 – contains a character that is representable (é)
        String isoString = "café";
        String isoEncoding = "ISO-8859-1";
        byte[] expectedIso = isoString.getBytes(isoEncoding);
        byte[] actualIso = StringUtilities.getBytes(isoString, isoEncoding);
        assertArrayEquals("ISO‑8859‑1 conversion should match Java's getBytes", expectedIso, actualIso);
    }
}
