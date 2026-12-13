package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code GraphComparator#getJavaDeltaProcessor()} method.
 */
public class GraphComparator_getJavaDeltaProcessor_3_SBDUTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the first processor instance
        DeltaProcessor processor1 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("Processor should not be null", processor1);
        // The concrete class is expected to be the inner class JavaDeltaProcessor
        assertThat("Processor should be an instance of JavaDeltaProcessor",
                processor1.getClass().getSimpleName(),
                Matchers.equalTo("JavaDeltaProcessor"));

        // Obtain a second processor instance and verify that a new object is created
        DeltaProcessor processor2 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("Second processor should not be null", processor2);
        assertNotSame("Each call should return a new processor instance", processor1, processor2);
    }
}
