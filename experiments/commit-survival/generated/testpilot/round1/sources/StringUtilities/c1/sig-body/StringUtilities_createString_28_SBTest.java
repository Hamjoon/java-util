package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_SBTest {

    @Test
    public void testCreateString() {
        // Normal case: valid UTF-8 bytes and encoding
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createString(helloBytes, "UTF-8");
        assertEquals("hello", result);

        // Null byte array should return null (regardless of encoding)
        assertNull(StringUtilities.createString(null, "UTF-8"));
        assertNull(StringUtilities.createString(null, "ISO-8859-1"));

        // Unsupported encoding should throw IllegalArgumentException with the expected message
        try {
            StringUtilities.createString(helloBytes, "UNSUPPORTED_ENCODING");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Encoding (UNSUPPORTED_ENCODING) is not supported by your JVM"));
        }
    }
}
