package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBDTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the processor via the static factory method
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // The processor must not be null
        assertNotNull("The JavaDeltaProcessor should not be null", processor);

        // The concrete class should be the expected inner class (JavaDeltaProcessor)
        // We cannot reference the inner class directly (it is package‑private), so we verify by name.
        String className = processor.getClass().getSimpleName();
        assertTrue("Processor class name should contain 'JavaDeltaProcessor'",
                className.contains("JavaDeltaProcessor"));

        // Verify that the processor implements the DeltaProcessor interface
        assertTrue("Processor should implement GraphComparator.DeltaProcessor",
                processor instanceof DeltaProcessor);
    }
}
