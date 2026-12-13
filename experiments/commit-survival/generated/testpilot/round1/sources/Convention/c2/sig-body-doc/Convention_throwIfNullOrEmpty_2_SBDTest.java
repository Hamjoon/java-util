package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SBDTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        String message = "value cannot be null or empty";

        // Case 1: null value should cause IllegalArgumentException
        try {
            Convention.throwIfNullOrEmpty(null, message);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }

        // Case 2: empty string should cause IllegalArgumentException
        try {
            Convention.throwIfNullOrEmpty("", message);
            fail("Expected IllegalArgumentException for empty value");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }

        // Case 3: non‑empty string should NOT throw an exception
        // If an exception is thrown the test will fail automatically.
        Convention.throwIfNullOrEmpty("non‑empty", message);
        // Additional sanity check – reaching this line means no exception was thrown.
        assertTrue(true);
    }
}
