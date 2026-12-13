package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ExceptionUtilities_getDeepestException_2_SBDTest {

    @Test
    public void testGetDeepestException() {
        // ----- Scenario 1: a chain of three nested exceptions -----
        IllegalArgumentException deepest = new IllegalArgumentException("deepest");
        RuntimeException middle = new RuntimeException("middle", deepest);
        Exception top = new Exception("top", middle);

        Throwable result = ExceptionUtilities.getDeepestException(top);
        // The deepest exception should be returned (identity check)
        assertSame("The deepest exception should be returned", deepest, result);

        // ----- Scenario 2: an exception with no cause -----
        NullPointerException single = new NullPointerException("single");
        Throwable singleResult = ExceptionUtilities.getDeepestException(single);
        // When there is no cause, the same instance should be returned
        assertSame("When no cause exists, the original exception should be returned", single, singleResult);

        // ----- Scenario 3: null argument handling -----
        try {
            ExceptionUtilities.getDeepestException(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected path – the utility does not guard against null inputs.
        }
    }
}
