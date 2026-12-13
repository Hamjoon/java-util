package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createString_28_SBUTest {

    @Test
    public void testCreateString() throws Exception {
        // 1. Normal case – UTF‑8 encoding
        byte[] utf8Bytes = "Hello, 世界".getBytes("UTF-8");
        String utf8Result = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("Hello, 世界", utf8Result);

        // 2. Normal case – ISO‑8859‑1 encoding (ASCII subset)
        byte[] isoBytes = "Simple ASCII".getBytes("ISO-8859-1");
        String isoResult = StringUtilities.createString(isoBytes, "ISO-8859-1");
        assertEquals("Simple ASCII", isoResult);

        // 3. Null byte array should return null (no exception)
        assertNull(StringUtilities.createString(null, "UTF-8"));

        // 4. Unsupported encoding should result in IllegalArgumentException
        String bogusEncoding = "UNSUPPORTED-ENCODING-XYZ";
        try {
            StringUtilities.createString(utf8Bytes, bogusEncoding);
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // Verify that the message mentions the problematic encoding
            assertTrue(e.getMessage().contains(bogusEncoding));
        }
    }
}
