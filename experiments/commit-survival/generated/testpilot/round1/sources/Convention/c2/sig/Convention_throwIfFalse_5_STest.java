package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;

public class Convention_throwIfFalse_5_STest {

    @Test
    public void testThrowIfFalse() {
        // When the condition is true, no exception should be thrown.
        Convention.throwIfFalse(true, "this should not fail");

        // When the condition is false, an IllegalArgumentException with the supplied
        // message should be thrown.
        try {
            Convention.throwIfFalse(false, "expected failure");
            fail("IllegalArgumentException expected but not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals("expected failure", e.getMessage());
        }
    }
}
