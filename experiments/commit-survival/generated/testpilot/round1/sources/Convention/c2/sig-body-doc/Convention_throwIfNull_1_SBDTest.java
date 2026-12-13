package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_SBDTest {

    @Test
    public void testThrowIfNull() {
        // Non‑null value should pass without exception
        Object notNull = new Object();
        Convention.throwIfNull(notNull, "This message should never be used");

        // Null value should cause IllegalArgumentException with the supplied message
        String expectedMessage = "value is null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
