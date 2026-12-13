package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_STest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Invoke the static method under test
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // Verify that a non‑null processor is returned
        assertNotNull("The JavaDeltaProcessor should not be null", processor);

        // Verify that the returned object implements the expected interface
        assertTrue("Returned object must implement GraphComparator.DeltaProcessor",
                processor instanceof GraphComparator.DeltaProcessor);
    }
}
