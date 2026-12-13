package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNullOrEmpty_2_SBDTest {

    @Test
    public void testThrowIfNullOrEmpty() {
        // No exception should be thrown for a non‑empty string
        Convention.throwIfNullOrEmpty("valid", "should not throw");

        // Null value should cause IllegalArgumentException with the supplied message
        String nullMessage = "null not allowed";
        try {
            Convention.throwIfNullOrEmpty(null, nullMessage);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(nullMessage, e.getMessage());
        }

        // Empty value should cause IllegalArgumentException with the supplied message
        String emptyMessage = "empty not allowed";
        try {
            Convention.throwIfNullOrEmpty("", emptyMessage);
            fail("Expected IllegalArgumentException for empty value");
        } catch (IllegalArgumentException e) {
            assertEquals(emptyMessage, e.getMessage());
        }
    }
}
