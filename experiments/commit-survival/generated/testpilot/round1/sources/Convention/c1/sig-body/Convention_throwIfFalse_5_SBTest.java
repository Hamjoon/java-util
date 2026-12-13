package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_SBTest {

    @Test
    public void testThrowIfFalse() {
        // Case 1: logic is true – no exception should be thrown.
        try {
            Convention.throwIfFalse(true, "should not throw");
        } catch (Exception e) {
            fail("Exception was thrown for true logic: " + e);
        }

        // Case 2: logic is false – IllegalArgumentException with the supplied message should be thrown.
        String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown.");
        } catch (IllegalArgumentException e) {
            assertEquals("Exception message does not match.", expectedMessage, e.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type thrown: " + e);
        }
    }
}
