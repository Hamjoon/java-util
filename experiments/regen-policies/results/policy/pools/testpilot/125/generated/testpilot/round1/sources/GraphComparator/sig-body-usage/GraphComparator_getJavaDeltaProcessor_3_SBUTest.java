package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;

import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBUTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain two processor instances
        GraphComparator.DeltaProcessor processor1 = GraphComparator.getJavaDeltaProcessor();
        GraphComparator.DeltaProcessor processor2 = GraphComparator.getJavaDeltaProcessor();

        // Verify that the returned processors are not null
        assertNotNull("First processor should not be null", processor1);
        assertNotNull("Second processor should not be null", processor2);

        // Verify that each call returns a new instance (not the same object)
        assertNotSame("Each call should return a distinct processor instance", processor1, processor2);

        // Verify that the returned object implements the expected interface
        assertTrue("Processor should implement GraphComparator.DeltaProcessor",
                processor1 instanceof GraphComparator.DeltaProcessor);
    }
}
