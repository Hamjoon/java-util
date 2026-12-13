package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_getBytes_25_SBUTest {

    @Test
    public void testGetBytes() throws Exception {
        // 1. Null input should return null
        assertNull("Null string should produce null byte array", StringUtilities.getBytes(null, "UTF-8"));

        // 2. Valid encoding should return the same bytes as String#getBytes
        String sample = "Café"; // contains a non‑ASCII character
        byte[] expected = sample.getBytes("UTF-8");
        byte[] actual = StringUtilities.getBytes(sample, "UTF-8");
        assertArrayEquals("Byte arrays should match for UTF-8 encoding", expected, actual);

        // 3. Unsupported encoding should result in IllegalArgumentException
        try {
            StringUtilities.getBytes("test", "UNSUPPORTED-ENCODING");
            fail("Expected IllegalArgumentException for an unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should contain the unsupported encoding name",
                       e.getMessage(), Matchers.containsString("UNSUPPORTED-ENCODING"));
        }
    }
}
