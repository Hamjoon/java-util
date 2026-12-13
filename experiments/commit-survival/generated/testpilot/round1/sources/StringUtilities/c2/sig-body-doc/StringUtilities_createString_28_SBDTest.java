package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createString_28_SBDTest {

    @Test
    public void testCreateString() {
        // 1. Normal conversion with a supported encoding (UTF-8)
        byte[] helloBytes = new byte[] { 104, 101, 108, 108, 111 }; // "hello"
        String result = StringUtilities.createString(helloBytes, "UTF-8");
        assertEquals("hello", result);

        // 2. Null byte array should return null (no exception)
        assertNull(StringUtilities.createString(null, "UTF-8"));

        // 3. Unsupported encoding should result in IllegalArgumentException
        byte[] sample = new byte[] { 0x41, 0x42 };
        try {
            StringUtilities.createString(sample, "THIS_ENCODING_DOES_NOT_EXIST");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the problematic encoding
            assertTrue(e.getMessage().contains("THIS_ENCODING_DOES_NOT_EXIST"));
        }
    }
}
