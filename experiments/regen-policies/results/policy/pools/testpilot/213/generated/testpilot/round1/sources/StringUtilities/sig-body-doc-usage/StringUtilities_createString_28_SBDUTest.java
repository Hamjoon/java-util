package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createString_28_SBDUTest {

    @Test
    public void testCreateString() {
        // 1. Normal case – UTF‑8 encoding
        String original = "Café 😊";
        byte[] utf8Bytes = StringUtilities.getUTF8Bytes(original);
        String fromUtf8 = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("String should be correctly reconstructed from UTF‑8 bytes", original, fromUtf8);

        // 2. Null byte array should return null (no NPE)
        assertNull("Null byte array must yield null result", StringUtilities.createString(null, "UTF-8"));

        // 3. Unsupported encoding must be wrapped in IllegalArgumentException
        byte[] someBytes = new byte[] { 0x41, 0x42, 0x43 }; // "ABC"
        try {
            StringUtilities.createString(someBytes, "THIS-ENCODING-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the unsupported encoding name",
                    e.getMessage().contains("THIS-ENCODING-DOES-NOT-EXIST"));
        }
    }
}
