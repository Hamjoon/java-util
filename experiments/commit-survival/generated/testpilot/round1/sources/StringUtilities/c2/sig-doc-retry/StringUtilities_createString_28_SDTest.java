package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createString_28_SDTest {

    @Test
    public void testCreateStringNormalEncodings() {
        // ----- Normal case: UTF‑8 encoding -----
        String original = "café ☕";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String fromUtf8 = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF‑8 conversion should produce the original string", original, fromUtf8);

        // ----- Normal case: ISO‑8859‑1 encoding (covers only latin‑1 chars) -----
        // For characters not representable in ISO‑8859‑1, the bytes will be replaced,
        // so we use a string that is fully representable.
        String latin1Original = "café";
        byte[] latin1Bytes = latin1Original.getBytes(StandardCharsets.ISO_8859_1);
        String fromLatin1 = StringUtilities.createString(latin1Bytes, "ISO-8859-1");
        assertEquals("ISO‑8859‑1 conversion should produce the original string", latin1Original, fromLatin1);
    }

    @Test
    public void testCreateStringUnsupportedEncodingThrows() {
        // ----- Unsupported encoding case -----
        // The current implementation throws IllegalArgumentException when the
        // supplied encoding is not supported. Verify that this exception is thrown.
        byte[] utf8Bytes = "café ☕".getBytes(StandardCharsets.UTF_8);
        try {
            StringUtilities.createString(utf8Bytes, "THIS_ENCODING_DOES_NOT_EXIST");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // Expected path – optionally verify that the message mentions the bad encoding
            assertTrue(e.getMessage().contains("THIS_ENCODING_DOES_NOT_EXIST"));
        }
    }
}
