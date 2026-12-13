package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SBTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // Case 1: null value should trigger IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null not allowed");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null not allowed", e.getMessage());
        }

        // Case 2: empty string should also trigger IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty not allowed");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals("empty not allowed", e.getMessage());
        }

        // Case 3: non‑empty string should NOT throw any exception
        // If an exception is thrown the test will fail automatically
        Convention.throwIfNullOrEmpty("valid", "should not throw");
    }
}
