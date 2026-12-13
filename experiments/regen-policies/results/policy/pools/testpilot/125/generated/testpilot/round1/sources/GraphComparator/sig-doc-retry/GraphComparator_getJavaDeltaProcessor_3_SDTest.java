package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;

import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SDTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the processor via the static method
        DeltaProcessor processor1 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The Java DeltaProcessor should not be null", processor1);
        assertTrue("Returned object must implement DeltaProcessor",
                processor1 instanceof DeltaProcessor);

        // Call the method a second time – the current implementation creates a new instance
        // each time, so we only verify that the two instances are of the same concrete class.
        DeltaProcessor processor2 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The second Java DeltaProcessor should not be null", processor2);
        assertEquals("Both processors should be instances of the same class",
                processor1.getClass(), processor2.getClass());

        // Verify that the processor's class name contains an indication that it is the Java implementation.
        String className = processor1.getClass().getSimpleName();
        assertTrue("Processor class name should indicate a Java implementation",
                className.toLowerCase().contains("java"));
    }
}
