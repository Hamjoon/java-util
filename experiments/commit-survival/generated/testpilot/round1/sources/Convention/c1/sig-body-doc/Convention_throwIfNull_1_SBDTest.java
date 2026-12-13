package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_SBDTest {

    @Test
    public void testThrowIfNull() {
        // When the value is non‑null, no exception should be thrown.
        try {
            Convention.throwIfNull(new Object(), "non‑null should not throw");
        } catch (IllegalArgumentException e) {
            fail("Unexpected IllegalArgumentException for a non‑null value");
        }

        // When the value is null, an IllegalArgumentException with the supplied
        // message must be thrown.
        String expectedMessage = "value is null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown for null value");
        } catch (IllegalArgumentException e) {
            assertEquals("Exception message should match the supplied message",
                         expectedMessage, e.getMessage());
        }
    }
}
