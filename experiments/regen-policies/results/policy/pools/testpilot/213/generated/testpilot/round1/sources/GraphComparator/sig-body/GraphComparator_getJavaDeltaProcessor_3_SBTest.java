package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;

import static org.junit.Assert.*;

public class GraphComparator_getJavaDeltaProcessor_3_SBTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the processor instance
        DeltaProcessor first = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The returned DeltaProcessor should not be null", first);

        // Verify that the concrete class name indicates the Java implementation
        String simpleName = first.getClass().getSimpleName();
        assertTrue("The DeltaProcessor implementation should be a JavaDeltaProcessor, but was: " + simpleName,
                simpleName.endsWith("JavaDeltaProcessor"));

        // Obtain a second instance and ensure a new object is created each call
        DeltaProcessor second = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("A second call to getJavaDeltaProcessor should also return a non‑null instance", second);
        assertNotSame("Each call to getJavaDeltaProcessor should return a distinct instance", first, second);
    }
}
