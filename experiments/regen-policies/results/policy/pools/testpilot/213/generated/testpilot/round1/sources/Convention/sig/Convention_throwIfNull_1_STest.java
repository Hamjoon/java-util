package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_STest {

    @Test
    public void testThrowIfNull() {
        // Case 1: non‑null value should not throw
        try {
            Convention.throwIfNull("not null", "should not matter");
        } catch (Exception e) {
            fail("Exception was thrown for a non‑null value: " + e);
        }

        // Case 2: null value should throw IllegalArgumentException with the supplied message
        String expectedMessage = "value must not be null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
