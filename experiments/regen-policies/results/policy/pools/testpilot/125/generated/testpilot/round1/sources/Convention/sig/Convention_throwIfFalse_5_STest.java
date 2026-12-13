package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Convention_throwIfFalse_5_STest {

    @Test
    public void testThrowIfFalse() {
        // When the condition is true, no exception should be thrown.
        try {
            Convention.throwIfFalse(true, "should not be thrown");
        } catch (Throwable t) {
            fail("Exception was thrown for a true condition: " + t);
        }

        // When the condition is false, an IllegalArgumentException with the supplied
        // message must be thrown.
        String expectedMessage = "condition failed";
        try {
            Convention.throwIfFalse(false, expectedMessage);
            fail("Expected IllegalArgumentException was not thrown.");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message matches the one supplied.
            assertThat(e.getMessage(), Matchers.is(expectedMessage));
        } catch (Throwable t) {
            fail("Unexpected exception type thrown: " + t);
        }
    }
}
