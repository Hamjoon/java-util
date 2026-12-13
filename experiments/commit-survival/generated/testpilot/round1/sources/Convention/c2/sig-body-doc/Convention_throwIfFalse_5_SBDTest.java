package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Convention_throwIfFalse_5_SBDTest {

    @Test
    public void testThrowIfFalse() {
        // When logic is true, no exception should be thrown.
        try {
            Convention.throwIfFalse(true, "should not throw");
        } catch (Exception e) {
            fail("Exception was thrown for true logic: " + e);
        }

        // When logic is false, an IllegalArgumentException with the supplied message should be thrown.
        String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("IllegalArgumentException was expected but not thrown.");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.is(expectedMessage));
        }
    }
}
