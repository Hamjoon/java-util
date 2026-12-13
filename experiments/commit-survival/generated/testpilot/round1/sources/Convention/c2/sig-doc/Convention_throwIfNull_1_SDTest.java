package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_SDTest {

    @Test
    public void testThrowIfNull() {
        // Non‑null value should pass without exception
        String notNull = "some value";
        Convention.throwIfNull(notNull, "should not throw");

        // Null value should cause IllegalArgumentException with the supplied message
        String expectedMessage = "value must not be null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
