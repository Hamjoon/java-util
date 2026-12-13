package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain two processors from the static factory method
        GraphComparator.DeltaProcessor p1 = GraphComparator.getJavaDeltaProcessor();
        GraphComparator.DeltaProcessor p2 = GraphComparator.getJavaDeltaProcessor();

        // The returned processor must not be null
        assertNotNull("Processor should not be null", p1);

        // Each call should return a new instance (not the same object)
        assertNotSame("Each call should return a new instance", p1, p2);

        // The concrete class should be the expected JavaDeltaProcessor
        assertEquals("JavaDeltaProcessor", p1.getClass().getSimpleName());

        // Verify that the object implements the expected nested interface
        assertTrue("Processor should implement GraphComparator.DeltaProcessor",
                p1 instanceof GraphComparator.DeltaProcessor);
    }
}
