package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_2_SBDTest {

    @Test
    public void testGetDeepestException() {
        // Build a chain of exceptions: top -> mid -> deep
        NullPointerException deep = new NullPointerException("deep");
        RuntimeException mid = new RuntimeException("mid", deep);
        IllegalArgumentException top = new IllegalArgumentException("top", mid);

        // Verify that the deepest exception is returned
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be the original NullPointerException", deep, result);

        // Verify that a single exception (no cause) returns itself
        IllegalStateException single = new IllegalStateException("single");
        assertSame("An exception without a cause should be returned unchanged", single,
                ExceptionUtilities.getDeepestException(single));
    }
}
