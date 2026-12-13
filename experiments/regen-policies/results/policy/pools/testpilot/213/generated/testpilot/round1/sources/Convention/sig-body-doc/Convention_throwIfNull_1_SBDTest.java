package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_SBDTest {

    @Test
    public void testThrowIfNull() {
        // Verify that a null value causes IllegalArgumentException with the supplied message
        String expectedMessage = "value must not be null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }

        // Verify that a non‑null value does NOT throw an exception
        Object nonNull = new Object();
        // No exception should be thrown; if one is, the test will fail automatically
        Convention.throwIfNull(nonNull, "this message is ignored");
        // Additional sanity check
        assertTrue(true);
    }
}
