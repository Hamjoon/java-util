package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SBDTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        String message = "value must not be null or empty";

        // Null value should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, message);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }

        // Empty string should also cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", message);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }

        // Non‑empty string should NOT throw an exception
        try {
            Convention.throwIfNullOrEmpty("non‑empty", message);
            // success – no exception thrown
        } catch (IllegalArgumentException e) {
            fail("Did not expect IllegalArgumentException for non‑empty string");
        }
    }
}
