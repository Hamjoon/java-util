package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_createString_28_SBUTest {

    @Test
    public void testCreateString() throws Exception {
        // 1. Normal conversion with a supported encoding (UTF‑8)
        String original = "Café";
        byte[] utf8Bytes = original.getBytes("UTF-8");
        String fromBytes = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("String should be reconstructed correctly using UTF‑8", original, fromBytes);

        // 2. Null byte array should yield null result
        assertNull("Null byte array must return null", StringUtilities.createString(null, "UTF-8"));

        // 3. Unsupported encoding must throw IllegalArgumentException with a clear message
        String bogusEncoding = "UNSUPPORTED-ENCODING-XYZ";
        try {
            StringUtilities.createString("test".getBytes(), bogusEncoding);
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should contain the problematic encoding",
                       e.getMessage(), Matchers.containsString(bogusEncoding));
        }
    }
}
