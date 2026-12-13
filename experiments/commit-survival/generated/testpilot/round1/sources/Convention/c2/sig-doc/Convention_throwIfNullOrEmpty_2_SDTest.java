package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SDTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // Case 1: null value should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty(null, "null message");
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("null message", e.getMessage());
        }

        // Case 2: empty string should cause IllegalArgumentException with the supplied message
        try {
            Convention.throwIfNullOrEmpty("", "empty message");
            fail("Expected IllegalArgumentException for empty value");
        } catch (IllegalArgumentException e) {
            assertEquals("empty message", e.getMessage());
        }

        // Case 3: non‑empty string should NOT throw an exception
        // (If an exception is thrown the test will fail automatically)
        Convention.throwIfNullOrEmpty("valid", "should not be used");
    }
}
