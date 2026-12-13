package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBDTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain two processor instances
        DeltaProcessor first  = GraphComparator.getJavaDeltaProcessor();
        DeltaProcessor second = GraphComparator.getJavaDeltaProcessor();

        // The method must never return null
        assertNotNull("The first DeltaProcessor should not be null", first);
        assertNotNull("The second DeltaProcessor should not be null", second);

        // Both instances must implement the DeltaProcessor interface
        assertTrue("First instance must be a DeltaProcessor", first instanceof DeltaProcessor);
        assertTrue("Second instance must be a DeltaProcessor", second instanceof DeltaProcessor);

        // Each call should produce a new, independent processor (not the same object)
        assertNotSame("Two calls should return distinct processor instances", first, second);
    }
}
