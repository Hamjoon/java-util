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
public class GraphComparator_getJavaDeltaProcessor_3_SDTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the processor
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // It must not be null
        assertNotNull("The Java DeltaProcessor should not be null", processor);

        // It must implement the expected interface
        assertTrue("Returned object must implement GraphComparator.DeltaProcessor",
                processor instanceof DeltaProcessor);

        // The concrete class name should indicate a Java‑specific implementation
        String simpleName = processor.getClass().getSimpleName();
        assertThat("Processor implementation name should contain 'Java'",
                simpleName, Matchers.containsString("Java"));
    }
}
