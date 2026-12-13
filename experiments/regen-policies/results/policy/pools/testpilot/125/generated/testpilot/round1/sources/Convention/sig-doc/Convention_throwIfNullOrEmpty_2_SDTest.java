package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SDTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        String message = "must not be null or empty";

        // null value should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, message);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }

        // empty string should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", message);
            fail("Expected IllegalArgumentException for empty value");
        } catch (IllegalArgumentException e) {
            assertEquals(message, e.getMessage());
        }

        // non‑empty string should NOT throw an exception
        try {
            Convention.throwIfNullOrEmpty("some value", message);
            // success – no exception expected
        } catch (Exception e) {
            fail("Did not expect any exception for a non‑empty string");
        }
    }
}
