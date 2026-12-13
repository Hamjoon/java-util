package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link GraphComparator#getJavaDeltaProcessor()}.
 */
public class GraphComparator_getJavaDeltaProcessor_3_SBDTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Obtain the processor the first time
        DeltaProcessor dp1 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The first DeltaProcessor instance should not be null", dp1);
        // The concrete class name should indicate it is the Java implementation
        assertThat("DeltaProcessor implementation class name should end with 'JavaDeltaProcessor'",
                dp1.getClass().getSimpleName(), Matchers.endsWith("JavaDeltaProcessor"));

        // Obtain the processor a second time and ensure a new instance is created
        DeltaProcessor dp2 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The second DeltaProcessor instance should not be null", dp2);
        assertNotSame("Two calls to getJavaDeltaProcessor() should return distinct instances",
                dp1, dp2);
    }
}
