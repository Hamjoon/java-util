package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Convention_throwIfNull_1_SBDTest {

    @Test
    public void testThrowIfNull() {
        // When the value is non‑null, no exception should be thrown.
        try {
            Convention.throwIfNull(new Object(), "non‑null value");
        } catch (Exception e) {
            fail("Unexpected exception for non‑null value: " + e);
        }

        // When the value is null, an IllegalArgumentException with the supplied message must be thrown.
        String expectedMessage = "value is null";
        try {
            Convention.throwIfNull(null, expectedMessage);
            fail("IllegalArgumentException expected but not thrown");
        } catch (IllegalArgumentException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
