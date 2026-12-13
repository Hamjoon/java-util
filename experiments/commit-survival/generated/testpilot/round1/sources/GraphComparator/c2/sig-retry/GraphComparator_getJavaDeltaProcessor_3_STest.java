package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code GraphComparator#getJavaDeltaProcessor()} method.
 */
public class GraphComparator_getJavaDeltaProcessor_3_STest {

    @Test
    public void testGetJavaDeltaProcessor() throws Exception {
        // Obtain the processor via the static method under test
        Object processor = GraphComparator.getJavaDeltaProcessor();

        // The processor must not be null
        assertNotNull("GraphComparator.getJavaDeltaProcessor() returned null", processor);

        // It must implement the expected GraphComparator.DeltaProcessor interface
        assertTrue("Returned object does not implement GraphComparator.DeltaProcessor",
                GraphComparator.DeltaProcessor.class.isInstance(processor));

        // Cast to the DeltaProcessor interface and invoke the process method directly
        GraphComparator.DeltaProcessor deltaProcessor = (GraphComparator.DeltaProcessor) processor;

        // Create a mock Command instance
        GraphComparator.Delta.Command mockCommand = Mockito.mock(GraphComparator.Delta.Command.class);

        // Call the process method – any exception will cause the test to fail
        deltaProcessor.process(mockCommand);
    }
}
