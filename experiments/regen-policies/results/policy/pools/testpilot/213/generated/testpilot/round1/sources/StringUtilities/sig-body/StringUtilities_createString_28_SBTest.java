package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createString_28_SBTest {

    @Test
    public void testCreateString() {
        // 1. Normal conversion with a supported encoding
        try {
            byte[] helloBytes = "hello".getBytes("UTF-8");
            String result = StringUtilities.createString(helloBytes, "UTF-8");
            assertEquals("hello", result);
        } catch (Exception e) {
            fail("Unexpected exception during normal conversion: " + e);
        }

        // 2. Null byte array should return null (regardless of encoding)
        String nullResult = StringUtilities.createString(null, "UTF-8");
        assertNull(nullResult);

        // 3. Unsupported encoding should result in IllegalArgumentException
        byte[] sample = new byte[] { 0x41, 0x42 };
        try {
            StringUtilities.createString(sample, "THIS-ENCODING-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException for unsupported encoding");
        } catch (IllegalArgumentException e) {
            // Verify that the message mentions the problematic encoding
            assertTrue(e.getMessage().contains("THIS-ENCODING-DOES-NOT-EXIST"));
        }
    }
}
