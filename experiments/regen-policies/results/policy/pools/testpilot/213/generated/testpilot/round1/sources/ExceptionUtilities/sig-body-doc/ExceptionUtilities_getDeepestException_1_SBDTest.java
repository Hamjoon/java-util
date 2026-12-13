package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_1_SBDTest {

    @Test
    public void testGetDeepestException() {
        // Build a nested exception chain: top -> middle -> deepest
        NullPointerException deepest = new NullPointerException("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        IllegalArgumentException top = new IllegalArgumentException("top", middle);

        // The utility should return the deepest (most nested) exception
        Throwable result = ExceptionUtilities.getDeepestException(top);
        assertSame("Should return the deepest cause", deepest, result);

        // When the supplied throwable has no cause, it should be returned unchanged
        IllegalStateException single = new IllegalStateException("single");
        Throwable resultSingle = ExceptionUtilities.getDeepestException(single);
        assertSame("When no cause, should return the same throwable", single, resultSingle);
    }
}
