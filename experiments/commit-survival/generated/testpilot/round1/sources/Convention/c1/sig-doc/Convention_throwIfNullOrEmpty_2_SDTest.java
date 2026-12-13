package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SDTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // Test that a null value triggers IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null message");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null message", e.getMessage());
        }

        // Test that an empty string triggers IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty message");
            fail("Expected IllegalArgumentException for empty value");
        } catch (IllegalArgumentException e) {
            assertEquals("empty message", e.getMessage());
        }

        // Test that a non‑empty, non‑null string does NOT throw an exception
        Convention.throwIfNullOrEmpty("valid", "should not throw");
        // If we reach this point, the method behaved correctly
        assertTrue(true);
    }
}
