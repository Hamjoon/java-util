package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_SBTest {

    @Test
    public void testThrowIfNull() {
        // Case 1: non‑null value should not throw
        Convention.throwIfNull(new Object(), "non‑null value should pass");

        // Case 2: null value should throw IllegalArgumentException with the supplied message
        String expectedMessage = "value is null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
