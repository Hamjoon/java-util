package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createString_28_SBDUTest {

    @Test
    public void testCreateString() {
        // 1. Normal conversion with a supported encoding (UTF-8)
        String original = "Café Münchner Kindl – こんにちは";
        byte[] utf8Bytes = StringUtilities.getUTF8Bytes(original);
        String roundTrip = StringUtilities.createString(utf8Bytes, "UTF-8");
        assertEquals("UTF-8 round‑trip should reproduce the original string", original, roundTrip);

        // 2. Null byte array should return null (no NPE)
        assertNull("Passing null byte array should return null", StringUtilities.createString(null, "UTF-8"));

        // 3. Unsupported encoding should be wrapped in IllegalArgumentException
        byte[] someBytes = new byte[] { 0x41, 0x42, 0x43 }; // "ABC"
        try {
            StringUtilities.createString(someBytes, "THIS_ENCODING_DOES_NOT_EXIST");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention the unsupported encoding",
                    e.getMessage().contains("THIS_ENCODING_DOES_NOT_EXIST"));
        }
    }
}
