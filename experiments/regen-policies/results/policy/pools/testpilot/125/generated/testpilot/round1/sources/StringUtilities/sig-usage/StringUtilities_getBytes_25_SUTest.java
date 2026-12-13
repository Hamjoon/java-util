package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.UnsupportedEncodingException;

public class StringUtilities_getBytes_25_SUTest {

    @Test
    public void testGetBytes() throws Exception {
        // Normal UTF‑8 encoding
        String utf8String = "café";
        byte[] expectedUtf8 = utf8String.getBytes("UTF-8");
        byte[] actualUtf8 = StringUtilities.getBytes(utf8String, "UTF-8");
        assertArrayEquals("UTF‑8 bytes should match java's getBytes", expectedUtf8, actualUtf8);

        // Normal ISO‑8859‑1 encoding
        String isoString = "café";
        byte[] expectedIso = isoString.getBytes("ISO-8859-1");
        byte[] actualIso = StringUtilities.getBytes(isoString, "ISO-8859-1");
        assertArrayEquals("ISO‑8859‑1 bytes should match java's getBytes", expectedIso, actualIso);

        // Invalid encoding should result in an exception (UnsupportedEncodingException or IllegalArgumentException)
        try {
            StringUtilities.getBytes("test", "THIS-ENCODING-DOES-NOT-EXIST");
            fail("Expected an exception for an unknown encoding");
        } catch (Exception e) {
            // The implementation may wrap the checked exception, so accept both possibilities
            assertTrue("Exception should be UnsupportedEncodingException or IllegalArgumentException",
                    e instanceof UnsupportedEncodingException || e instanceof IllegalArgumentException);
        }
    }
}
