package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_2_SDTest {

    @Test
    public void testGetDeepestException() {
        // Build a nested exception chain: top -> middle -> deepest
        IllegalArgumentException deepest = new IllegalArgumentException("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        Exception top = new Exception("top", middle);

        // The utility should return the deepest (most nested) cause
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("The deepest exception should be returned", deepest, result);

        // When the supplied throwable has no cause, it should be returned unchanged
        NullPointerException single = new NullPointerException("single");
        Throwable singleResult = ExceptionUtilities.getDeepestException(single);
        assertSame("A throwable without a cause should be returned as‑is", single, singleResult);
    }
}
