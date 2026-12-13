package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBUTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the first processor instance
        DeltaProcessor processor1 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The processor should not be null", processor1);
        // Verify that the concrete class name contains the expected inner‑class name
        assertTrue("Processor should be an instance of JavaDeltaProcessor",
                processor1.getClass().getSimpleName().contains("JavaDeltaProcessor"));

        // Obtain a second processor instance and ensure a new object is created each call
        DeltaProcessor processor2 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The second processor should not be null", processor2);
        assertNotSame("Each call should return a distinct processor instance", processor1, processor2);
    }
}
