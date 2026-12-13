package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_createString_28_SBTest {

    @Test
    public void testCreateString() {
        // Normal case: UTF-8 encoding
        String original = "Hello, 世界!";
        byte[] utf8Bytes = original.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String result = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("String should be correctly reconstructed using UTF-8", original, result);

        // Null byte array should return null
        assertNull("Null byte array must produce null result", StringUtilities.createString(null, "UTF-8"));

        // Unsupported encoding should throw IllegalArgumentException with proper message
        String badEncoding = "UNSUPPORTED_ENCODING_123";
        try {
            StringUtilities.createString("test".getBytes(), badEncoding);
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString(String.format("Encoding (%s) is not supported by your JVM", badEncoding)));
        }
    }
}
