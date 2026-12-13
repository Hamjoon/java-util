package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getBytes_25_SBDTest {

    @Test
    public void testGetBytes() {
        // Normal case – UTF‑8 encoding
        String original = "café";
        byte[] expected = original.getBytes(StandardCharsets.UTF_8);
        byte[] actual = StringUtilities.getBytes(original, "UTF-8");
        assertArrayEquals("Bytes should match UTF‑8 encoding", expected, actual);

        // Null input should return null (no NPE)
        assertNull("Null string should return null", StringUtilities.getBytes(null, "UTF-8"));

        // Unsupported encoding should be wrapped in IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED_ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("UNSUPPORTED_ENCODING"));
        }
    }
}
