package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code GraphComparator#getJavaDeltaProcessor()} method.
 */
public class GraphComparator_getJavaDeltaProcessor_3_SBDTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the processor via the static factory method
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // The processor must not be null
        assertNotNull("The JavaDeltaProcessor should not be null", processor);

        // It must implement the DeltaProcessor interface
        assertTrue("Returned object must implement GraphComparator.DeltaProcessor",
                processor instanceof GraphComparator.DeltaProcessor);

        // Its concrete class name should contain 'JavaDeltaProcessor'
        String simpleName = processor.getClass().getSimpleName();
        assertThat("Processor class name should indicate a JavaDeltaProcessor",
                simpleName, Matchers.containsString("JavaDeltaProcessor"));
    }
}
