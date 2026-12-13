package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfNull_1_SBTest {

    @Test
    public void testThrowIfNull() {
        // Non‑null value should not cause an exception
        try {
            Convention.throwIfNull("not null", "should not throw");
        } catch (Exception e) {
            fail("No exception expected for non‑null value, but got: " + e);
        }

        // Null value should cause IllegalArgumentException with the supplied message
        String expectedMessage = "value is null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("IllegalArgumentException expected when value is null");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
