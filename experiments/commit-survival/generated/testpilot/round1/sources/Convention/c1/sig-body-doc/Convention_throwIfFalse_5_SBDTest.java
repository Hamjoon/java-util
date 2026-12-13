package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_SBDTest {

    @Test
    public void testThrowIfFalse() {
        // Case 1: logic is true – no exception should be thrown.
        try {
            Convention.throwIfFalse(true, "should not throw");
        } catch (Exception e) {
            fail("No exception expected when logic is true, but got: " + e);
        }

        // Case 2: logic is false – IllegalArgumentException with the supplied message should be thrown.
        String expectedMessage = "validation failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("IllegalArgumentException expected when logic is false");
        } catch (IllegalArgumentException e) {
            assertEquals("Exception message should match the supplied message",
                         expectedMessage, e.getMessage());
        }
    }
}
