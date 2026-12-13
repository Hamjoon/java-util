package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link GraphComparator#getJavaDeltaProcessor()}.
 */
public class GraphComparator_getJavaDeltaProcessor_3_STest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // First call – should return a non‑null processor
        DeltaProcessor processor1 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The Java DeltaProcessor should not be null", processor1);
        assertThat("Processor should implement GraphComparator.DeltaProcessor",
                processor1, Matchers.instanceOf(DeltaProcessor.class));

        // Second call – verify that a processor is returned and that it is of the same type.
        // The implementation is not required to be a singleton, so we only check type equality.
        DeltaProcessor processor2 = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("The second Java DeltaProcessor should not be null", processor2);
        assertThat("Second processor should implement GraphComparator.DeltaProcessor",
                processor2, Matchers.instanceOf(DeltaProcessor.class));

        // Ensure both processors are of the same concrete class (e.g., JavaDeltaProcessor)
        assertEquals("Both processors should be of the same concrete class",
                processor1.getClass(), processor2.getClass());
    }
}
