package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_1_STest {

    @Test
    public void testGetDeepestException() {
        // Case 1: exception without a cause should be returned as‑is
        IllegalArgumentException single = new IllegalArgumentException("single");
        assertSame("When there is no cause the same exception should be returned",
                single, ExceptionUtilities.getDeepestException(single));

        // Case 2: a chain of causes – the deepest (last) cause should be returned
        NullPointerException deepest = new NullPointerException("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        IllegalStateException top = new IllegalStateException("top", middle);

        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception in the chain should be returned", deepest, result);
    }
}
