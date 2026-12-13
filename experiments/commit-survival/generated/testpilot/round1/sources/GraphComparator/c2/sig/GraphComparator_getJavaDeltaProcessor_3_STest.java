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

        // The processor should expose a method named 'process' that accepts a GraphComparator.Delta.Command
        java.lang.reflect.Method processMethod = processor.getClass()
                .getMethod("process", GraphComparator.Delta.Command.class);
        assertNotNull("Processor does not have a process(Command) method", processMethod);

        // Create a mock Command instance and invoke the process method to ensure it can be called without error
        GraphComparator.Delta.Command mockCommand = Mockito.mock(GraphComparator.Delta.Command.class);
        // The method may be void or return a value; we simply invoke it and ignore the result
        processMethod.invoke(processor, mockCommand);
    }
}
