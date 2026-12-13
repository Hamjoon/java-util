package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_SDTest {

    @Test
    public void testThrowIfFalse() {
        // Case 1: logic true – should NOT throw any exception
        try {
            Convention.throwIfFalse(true, "should not fail");
        } catch (Throwable t) {
            fail("Unexpected exception when logic is true: " + t);
        }

        // Case 2: logic false – should throw IllegalArgumentException with the supplied message
        String expectedMessage = "validation failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            // Verify that the message matches exactly what was supplied
            assertEquals("Exception message does not match", expectedMessage, e.getMessage());
        } catch (Throwable t) {
            fail("Unexpected exception type thrown: " + t);
        }
    }
}
