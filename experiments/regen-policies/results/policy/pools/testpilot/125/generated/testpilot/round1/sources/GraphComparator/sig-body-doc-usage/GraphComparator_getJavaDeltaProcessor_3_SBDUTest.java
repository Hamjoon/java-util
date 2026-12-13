package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBDUTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain two processors – the method should return a fresh instance each time.
        GraphComparator.DeltaProcessor processor1 = GraphComparator.getJavaDeltaProcessor();
        GraphComparator.DeltaProcessor processor2 = GraphComparator.getJavaDeltaProcessor();

        // Basic sanity checks
        assertNotNull("The processor must not be null", processor1);
        assertNotNull("The processor must not be null", processor2);
        assertNotSame("Each call should return a new instance", processor1, processor2);

        // Verify the concrete implementation class name contains the expected suffix.
        String className = processor1.getClass().getSimpleName();
        assertTrue("Processor should be an instance of JavaDeltaProcessor",
                className.contains("JavaDeltaProcessor"));
    }
}
