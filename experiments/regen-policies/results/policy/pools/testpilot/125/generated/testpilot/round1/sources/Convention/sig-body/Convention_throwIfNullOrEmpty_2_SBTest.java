package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SBTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // Test null value – should throw IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null not allowed");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null not allowed", e.getMessage());
        }

        // Test empty string – should also throw IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty not allowed");
            fail("Expected IllegalArgumentException for empty value");
        } catch (IllegalArgumentException e) {
            assertEquals("empty not allowed", e.getMessage());
        }

        // Test non‑empty string – should NOT throw any exception
        try {
            Convention.throwIfNullOrEmpty("valid", "should not throw");
        } catch (Exception e) {
            fail("Did not expect any exception for non‑empty value, but got: " + e);
        }
    }
}
