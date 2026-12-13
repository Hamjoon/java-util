package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Convention_throwIfFalse_5_SBTest {

    @Test
    public void testThrowIfFalse() {
        // When the condition is true, no exception should be thrown.
        Convention.throwIfFalse(true, "this message is ignored");
        // If we get here the call succeeded as expected.

        // When the condition is false, an IllegalArgumentException with the supplied
        // message must be thrown.
        String expectedMessage = "logic failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), is(expectedMessage));
        }
    }
}
