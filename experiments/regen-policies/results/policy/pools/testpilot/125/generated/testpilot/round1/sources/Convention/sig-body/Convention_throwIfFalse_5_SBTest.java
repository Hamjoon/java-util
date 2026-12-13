package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_SBTest {

    @Test
    public void testThrowIfFalse() {
        // When the condition is true, no exception should be thrown.
        try {
            Convention.throwIfFalse(true, "should not throw");
        } catch (Exception e) {
            fail("Unexpected exception for true condition: " + e);
        }

        // When the condition is false, an IllegalArgumentException with the given message must be thrown.
        final String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
