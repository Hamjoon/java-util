package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_STest {

    @Test
    public void testCreateString() {
        // Normal case – UTF‑8 bytes decoded with UTF‑8 encoding
        byte[] utf8Bytes = "café".getBytes(StandardCharsets.UTF_8);
        String decoded = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("café", decoded);

        // Empty byte array should produce an empty string
        assertEquals("", StringUtilities.createString(new byte[0], "UTF-8"));

        // Unsupported encoding – the utility is expected to throw an unchecked exception
        try {
            StringUtilities.createString(utf8Bytes, "THIS_ENCODING_DOES_NOT_EXIST");
            fail("Expected an exception for an unsupported encoding");
        } catch (RuntimeException | java.io.UnsupportedEncodingException e) {
            // Expected path – the method should not succeed with an invalid charset name
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("unsupported"));
        }
    }
}
