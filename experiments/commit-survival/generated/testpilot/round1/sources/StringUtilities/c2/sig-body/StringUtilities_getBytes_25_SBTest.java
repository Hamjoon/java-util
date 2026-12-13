package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_getBytes_25_SBTest {

    @Test
    public void testGetBytes() throws Exception {
        // Normal case: valid string and supported encoding
        String original = "hello";
        byte[] expected = original.getBytes("UTF-8");
        assertArrayEquals("Bytes should match UTF-8 encoding", expected,
                StringUtilities.getBytes(original, "UTF-8"));

        // Null string should return null (no NPE)
        assertNull("Null input string should yield null result",
                StringUtilities.getBytes(null, "UTF-8"));

        // Unsupported encoding should be wrapped in IllegalArgumentException
        String badEncoding = "UNSUPPORTED_ENCODING_123";
        try {
            StringUtilities.getBytes("test", badEncoding);
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should mention the bad encoding",
                    e.getMessage(),
                    Matchers.containsString(String.format("Encoding (%s) is not supported", badEncoding)));
        }
    }
}
