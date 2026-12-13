package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // First call – should return a non‑null instance of the expected inner class
        GraphComparator.DeltaProcessor dp1 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The first DeltaProcessor should not be null", dp1);
        // Verify the concrete class name (cannot use instanceof because the inner class is private)
        assertEquals("The class name should match the inner class name",
                "com.cedarsoftware.util.GraphComparator$JavaDeltaProcessor",
                dp1.getClass().getName());

        // Second call – should produce a new, distinct instance
        GraphComparator.DeltaProcessor dp2 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The second DeltaProcessor should not be null", dp2);
        assertNotSame("Two calls to getJavaDeltaProcessor() should return different instances",
                dp1, dp2);
        // Verify the concrete class name for the second instance as well
        assertEquals("The second instance should also be of type GraphComparator$JavaDeltaProcessor",
                "com.cedarsoftware.util.GraphComparator$JavaDeltaProcessor",
                dp2.getClass().getName());
    }
}
