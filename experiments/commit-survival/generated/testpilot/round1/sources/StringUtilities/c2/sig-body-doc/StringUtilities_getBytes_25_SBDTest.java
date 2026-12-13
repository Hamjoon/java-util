package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_getBytes_25_SBDTest {

    @Test
    public void testGetBytes() throws Exception {
        // 1. Normal case – verify bytes are correctly encoded with a supported charset.
        String sample = "café";
        byte[] expected = sample.getBytes("UTF-8");
        byte[] actual = StringUtilities.getBytes(sample, "UTF-8");
        assertArrayEquals("UTF-8 encoding should match Java's built‑in conversion", expected, actual);

        // 2. Null input – method should return null rather than throwing.
        assertNull("Null string should result in null byte array", StringUtilities.getBytes(null, "UTF-8"));

        // 3. Unsupported encoding – should wrap the UnsupportedEncodingException in an IllegalArgumentException.
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
            fail("Expected IllegalArgumentException for an unsupported charset");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("UNSUPPORTED-ENCODING"));
        }
    }
}
