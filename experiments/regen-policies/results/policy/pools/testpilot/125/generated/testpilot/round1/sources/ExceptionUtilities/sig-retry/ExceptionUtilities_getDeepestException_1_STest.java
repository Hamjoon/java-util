package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_1_STest {

    @Test
    public void testGetDeepestException() {
        // Build a chain of exceptions: top -> middle -> root
        Throwable root = new IllegalArgumentException("root");
        Throwable middle = new RuntimeException("middle", root);
        Throwable top = new Exception("top", middle);

        // The deepest exception should be the root cause
        Throwable deepest = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be the root cause", root, deepest);

        // When there is no cause, the method should return the original exception
        Throwable single = new NullPointerException("single");
        assertSame("A single exception should be returned unchanged", single,
                ExceptionUtilities.getDeepestException(single));

        // Null input currently throws NullPointerException – verify that behavior
        try {
            ExceptionUtilities.getDeepestException(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException ignored) {
            // Expected outcome
        }
    }
}
