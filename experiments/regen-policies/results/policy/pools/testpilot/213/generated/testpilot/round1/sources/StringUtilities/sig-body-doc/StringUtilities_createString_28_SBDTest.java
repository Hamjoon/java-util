package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_SBDTest {

    @Test
    public void testCreateString() {
        // 1. Normal conversion with a supported encoding (UTF-8)
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createString(helloBytes, "UTF-8");
        assertEquals("hello", result);

        // 2. Null byte array should return null (no NPE)
        assertNull(StringUtilities.createString(null, "UTF-8"));

        // 3. Unsupported encoding should throw IllegalArgumentException
        try {
            StringUtilities.createString(helloBytes, "UNSUPPORTED-ENCODING-XYZ");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the problematic encoding
            assertThat(e.getMessage(), Matchers.containsString("UNSUPPORTED-ENCODING-XYZ"));
        }
    }
}
