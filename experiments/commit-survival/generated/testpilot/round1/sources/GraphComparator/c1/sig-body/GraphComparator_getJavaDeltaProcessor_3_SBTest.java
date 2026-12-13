package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain two instances to verify a new object is created each call
        GraphComparator.DeltaProcessor dp1 = GraphComparator.getJavaDeltaProcessor();
        GraphComparator.DeltaProcessor dp2 = GraphComparator.getJavaDeltaProcessor();

        // Basic sanity checks
        assertNotNull("The DeltaProcessor should not be null", dp1);
        assertNotNull("The second DeltaProcessor should not be null", dp2);
        assertNotSame("Each call should return a distinct instance", dp1, dp2);

        // Verify the concrete implementation class name contains the expected suffix
        String className = dp1.getClass().getSimpleName();
        assertTrue("Implementation class name should contain 'JavaDeltaProcessor'",
                className.contains("JavaDeltaProcessor"));
    }
}
