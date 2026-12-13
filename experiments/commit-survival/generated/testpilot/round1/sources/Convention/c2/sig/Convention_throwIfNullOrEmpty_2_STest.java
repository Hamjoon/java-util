package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_STest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // null value should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null not allowed");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null not allowed", e.getMessage());
        }

        // empty string should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty not allowed");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals("empty not allowed", e.getMessage());
        }

        // non‑empty string should pass without throwing
        Convention.throwIfNullOrEmpty("valid", "should not throw");
    }
}
