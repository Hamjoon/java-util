package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ExceptionUtilities_getDeepestException_1_SBTest {

    @Test
    public void testGetDeepestException() {
        // Build a chain of exceptions: top -> middle -> deepest
        IllegalArgumentException deepest = new IllegalArgumentException("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        Exception top = new Exception("top", middle);

        // The utility should walk the chain and return the deepest cause.
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("Should return the deepest cause", deepest, result);

        // When the supplied throwable has no cause, it should be returned unchanged.
        NullPointerException single = new NullPointerException("single");
        assertSame("Single exception should return itself",
                single,
                ExceptionUtilities.getDeepestException(single));

        // Passing null should result in a NullPointerException (the method does not guard against null).
        try {
            ExceptionUtilities.getDeepestException(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException ignored) {
            // Expected exception.
        }
    }
}
