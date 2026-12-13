package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_STest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // No exception should be thrown for a non‑null, non‑empty value
        Convention.throwIfNullOrEmpty("valid", "should not fail");

        // Null value should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null value not allowed");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null value not allowed", e.getMessage());
        }

        // Empty string should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty value not allowed");
            fail("Expected IllegalArgumentException for empty value");
        } catch (IllegalArgumentException e) {
            assertEquals("empty value not allowed", e.getMessage());
        }
    }
}
