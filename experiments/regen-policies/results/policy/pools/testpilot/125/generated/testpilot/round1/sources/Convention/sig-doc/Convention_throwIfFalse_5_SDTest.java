package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_SDTest {

    @Test
    public void testThrowIfFalse() {
        // When logic is true, no exception should be thrown
        Convention.throwIfFalse(true, "no exception expected");

        // When logic is false, an IllegalArgumentException should be thrown with the provided message
        String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
