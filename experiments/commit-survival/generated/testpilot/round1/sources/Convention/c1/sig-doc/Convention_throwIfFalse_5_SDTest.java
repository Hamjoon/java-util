package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_SDTest {

    @Test
    public void testThrowIfFalse() {
        // When the logic is true, no exception should be thrown.
        Convention.throwIfFalse(true, "this should not throw");

        // When the logic is false, an IllegalArgumentException with the supplied message should be thrown.
        String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown when logic is false");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
