package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_SBDTest {

    @Test
    public void testThrowIfFalse() {
        // When logic is true, no exception should be thrown.
        Convention.throwIfFalse(true, "this should not fail");

        // When logic is false, an IllegalArgumentException with the given message must be thrown.
        String expectedMessage = "validation failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
