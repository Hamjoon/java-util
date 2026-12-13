package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_getBytes_25_SBTest {

    @Test
    public void testGetBytes() {
        // Normal case – UTF‑8 encoding
        byte[] expected = new byte[] { 'h', 'e', 'l', 'l', 'o' };
        byte[] actual = StringUtilities.getBytes("hello", "UTF-8");
        assertArrayEquals("Bytes for UTF‑8 should match", expected, actual);

        // Null string should return null (no NPE)
        assertNull("Null input string must return null", StringUtilities.getBytes(null, "UTF-8"));

        // Unsupported encoding must throw IllegalArgumentException with a clear message
        try {
            StringUtilities.getBytes("test", "THIS_ENCODING_DOES_NOT_EXIST");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                       Matchers.containsString("THIS_ENCODING_DOES_NOT_EXIST"));
        }
    }
}
