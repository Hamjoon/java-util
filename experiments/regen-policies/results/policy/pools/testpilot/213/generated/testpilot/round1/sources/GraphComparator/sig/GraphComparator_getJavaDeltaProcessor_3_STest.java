package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@code GraphComparator#getJavaDeltaProcessor()} method.
 * The test verifies that the method returns a non‑null instance of the
 * expected {@code GraphComparator.DeltaProcessor} type and that the concrete
 * implementation class name follows the naming convention used by the library
 * (i.e., it contains the word “JavaDeltaProcessor”). This provides a basic
 * sanity check without depending on the internal processing logic of the
 * processor.
 */
public class GraphComparator_getJavaDeltaProcessor_3_STest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Invoke the static method under test
        GraphComparator.DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();

        // The processor must not be null
        assertNotNull("The JavaDeltaProcessor should not be null", processor);

        // It must be an instance of the expected inner type
        assertTrue("Returned object should implement GraphComparator.DeltaProcessor",
                processor instanceof GraphComparator.DeltaProcessor);

        // The concrete class name should contain the expected identifier.
        // This guards against accidental refactoring that changes the implementation class.
        String className = processor.getClass().getSimpleName();
        assertThat("Implementation class name should indicate a Java delta processor",
                className, containsString("JavaDeltaProcessor"));
    }
}
