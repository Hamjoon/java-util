package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SBTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // Null value should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null message");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null message", e.getMessage());
        }

        // Empty string should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty message");
            fail("Expected IllegalArgumentException for empty value");
        } catch (IllegalArgumentException e) {
            assertEquals("empty message", e.getMessage());
        }

        // Non‑empty string should NOT throw an exception
        try {
            Convention.throwIfNullOrEmpty("nonEmpty", "should not throw");
        } catch (Exception e) {
            fail("Did not expect any exception for non‑empty value, but got: " + e);
        }
    }
}
