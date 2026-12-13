package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_STest {

    @Test
    public void testThrowIfNull() {
        // When the value is non‑null, no exception should be thrown.
        Convention.throwIfNull(new Object(), "non‑null value should not cause an exception");

        // When the value is null, an IllegalArgumentException with the supplied message should be thrown.
        String expectedMessage = "value must not be null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown for null value");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
