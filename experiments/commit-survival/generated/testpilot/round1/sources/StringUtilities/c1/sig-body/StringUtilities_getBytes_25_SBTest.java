package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_getBytes_25_SBTest {

    @Test
    public void testGetBytes() {
        // 1. Normal case – known encoding, non‑null string
        String original = "Cedar Software™ – こんにちは";
        String encoding = "UTF-8";
        byte[] expected = original.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] actual = StringUtilities.getBytes(original, encoding);
        assertArrayEquals("Bytes should match the UTF‑8 representation of the string", expected, actual);

        // 2. Null string should return null (no exception)
        assertNull("Passing a null string should return null", StringUtilities.getBytes(null, encoding));

        // 3. Unsupported encoding should be wrapped in IllegalArgumentException
        String badEncoding = "UNSUPPORTED_ENCODING_12345";
        try {
            StringUtilities.getBytes("test", badEncoding);
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString(badEncoding));
        }
    }
}
