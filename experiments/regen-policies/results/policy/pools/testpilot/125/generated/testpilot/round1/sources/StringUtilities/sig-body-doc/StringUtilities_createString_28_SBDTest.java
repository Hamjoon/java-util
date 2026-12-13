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
        // Normal conversion with a supported encoding
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createString(helloBytes, "UTF-8");
        assertEquals("hello", result);

        // Null byte array should return null (no NPE)
        assertNull(StringUtilities.createString(null, "UTF-8"));

        // Unsupported encoding should be wrapped in IllegalArgumentException
        try {
            StringUtilities.createString(helloBytes, "UNSUPPORTED_ENCODING_123");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("UNSUPPORTED_ENCODING_123"));
        }
    }
}
