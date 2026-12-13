package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SBDTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // Null value should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null not allowed");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null not allowed", e.getMessage());
        }

        // Empty string should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty not allowed");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals("empty not allowed", e.getMessage());
        }

        // Non‑empty string should NOT throw any exception
        try {
            Convention.throwIfNullOrEmpty("valid", "should not throw");
        } catch (Exception e) {
            fail("Did not expect any exception for a non‑empty string, but got: " + e);
        }
    }
}
