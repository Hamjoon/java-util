package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_STest {

    @Test
    public void testThrowIfNull() {
        // Case 1: non‑null value should pass without exception
        Object notNull = new Object();
        Convention.throwIfNull(notNull, "should not throw");

        // Case 2: null value should cause IllegalArgumentException with the supplied message
        String expectedMessage = "value is null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
