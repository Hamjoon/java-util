package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Convention_throwIfNull_1_SBTest {

    @Test
    public void testThrowIfNull() {
        // Case 1: value is non‑null – method should return silently
        try {
            Convention.throwIfNull(new Object(), "should not throw");
        } catch (Exception e) {
            fail("Unexpected exception for non‑null value: " + e);
        }

        // Case 2: value is null – method must throw IllegalArgumentException with the supplied message
        String expectedMessage = "value must not be null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message matches exactly what was supplied
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }
}
