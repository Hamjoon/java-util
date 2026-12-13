package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SBTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        String message = "value must not be null or empty";

        // Case 1: null value should throw IllegalArgumentException with the given message
        try {
            Convention.throwIfNullOrEmpty(null, message);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }

        // Case 2: empty string should also throw IllegalArgumentException with the given message
        try {
            Convention.throwIfNullOrEmpty("", message);
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }

        // Case 3: non‑empty string should NOT throw any exception
        try {
            Convention.throwIfNullOrEmpty("nonEmpty", message);
        } catch (Exception e) {
            fail("Did not expect any exception for non‑empty string, but got: " + e);
        }
    }
}
