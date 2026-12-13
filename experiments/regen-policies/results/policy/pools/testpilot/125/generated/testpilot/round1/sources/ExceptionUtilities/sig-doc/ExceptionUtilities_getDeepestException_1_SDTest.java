package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_1_SDTest {

    @Test
    public void testGetDeepestException() {
        // Build a chain of exceptions: top -> middle -> deepest
        IllegalArgumentException deepest = new IllegalArgumentException("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        Exception top = new Exception("top", middle);

        // Verify that the deepest exception is returned for a nested chain
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be returned for a nested chain", deepest, result);

        // Verify that when there is no cause, the same exception is returned
        Throwable resultWhenNoCause = ExceptionUtilities.getDeepestException(deepest);
        assertSame("When there is no cause, the original exception should be returned", deepest, resultWhenNoCause);
    }
}
