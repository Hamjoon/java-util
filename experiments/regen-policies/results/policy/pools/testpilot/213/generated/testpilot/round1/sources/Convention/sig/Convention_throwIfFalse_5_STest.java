package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_STest {

    @Test
    public void testThrowIfFalse() {
        // When the condition is true, no exception should be thrown.
        Convention.throwIfFalse(true, "this should not throw");

        // When the condition is false, an IllegalArgumentException with the supplied
        // message must be thrown.
        final String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
