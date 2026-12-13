package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;

import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SDTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the Java DeltaProcessor from GraphComparator
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // The processor must not be null
        assertNotNull("The Java DeltaProcessor should not be null", processor);

        // It must be an instance of the expected inner interface
        assertTrue("Returned object should implement GraphComparator.DeltaProcessor",
                processor instanceof GraphComparator.DeltaProcessor);

        // Verify that the concrete class name contains an indication that it is the Java implementation.
        // This is a lightweight sanity‑check that we got the correct processor without relying on
        // internal implementation details.
        String className = processor.getClass().getSimpleName();
        assertTrue("Processor class name should indicate a Java implementation",
                className.toLowerCase().contains("java"));
    }
}
