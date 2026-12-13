package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SDTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // Null value should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null value");
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException e) {
            assertEquals("null value", e.getMessage());
        }

        // Empty string should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty value");
            fail("Expected IllegalArgumentException for empty input");
        } catch (IllegalArgumentException e) {
            assertEquals("empty value", e.getMessage());
        }

        // Non‑empty string should NOT throw an exception
        try {
            Convention.throwIfNullOrEmpty("valid", "should not throw");
        } catch (Exception e) {
            fail("Did not expect any exception for non‑empty input, but got: " + e);
        }

        // Additional sanity check – method returns normally
        assertTrue(true);
    }
}
