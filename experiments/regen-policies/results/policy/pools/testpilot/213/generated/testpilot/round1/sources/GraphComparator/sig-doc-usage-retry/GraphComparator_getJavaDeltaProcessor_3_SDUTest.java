package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code GraphComparator#getJavaDeltaProcessor()} method.
 */
public class GraphComparator_getJavaDeltaProcessor_3_SDUTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the processor
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // Basic sanity checks
        assertNotNull("The JavaDeltaProcessor should not be null", processor);
        assertTrue("The returned object must implement DeltaProcessor",
                processor instanceof DeltaProcessor);

        // Verify that the processor can be invoked without throwing an exception.
        // The DeltaProcessor interface defines a method `process(Object, Delta)`,
        // so we can call it directly.
        Delta mockDelta = Mockito.mock(Delta.class);
        Object dummyTarget = new Object();

        try {
            processor.process(dummyTarget, mockDelta);
        } catch (Exception e) {
            fail("Invoking JavaDeltaProcessor.process threw an exception: " + e);
        }
    }
}
