package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_2_SBTest {

    @Test
    public void testGetDeepestException() {
        // Build a chain of exceptions: top -> middle -> deepest
        NullPointerException deepest = new NullPointerException("deep");
        RuntimeException middle = new RuntimeException("middle", deepest);
        IllegalArgumentException top = new IllegalArgumentException("top", middle);

        // The utility should return the deepest cause
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be returned", deepest, result);
        assertEquals("Message of deepest exception should match", "deep", result.getMessage());

        // When there is no cause, the same exception should be returned
        IllegalStateException single = new IllegalStateException("single");
        assertSame("A single exception should be returned unchanged", single,
                ExceptionUtilities.getDeepestException(single));

        // Passing null should result in a NullPointerException (as per method contract)
        try {
            ExceptionUtilities.getDeepestException(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException ignored) {
            // Expected outcome
        }
    }
}
