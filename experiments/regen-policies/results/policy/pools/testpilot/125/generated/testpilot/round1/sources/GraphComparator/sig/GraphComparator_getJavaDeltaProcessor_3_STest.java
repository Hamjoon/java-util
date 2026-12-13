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

        // Second call – the implementation is expected to be a singleton,
        // so the same instance should be returned
        DeltaProcessor processor2 = GraphComparator.getJavaDeltaProcessor();
        assertSame("Subsequent calls should return the same DeltaProcessor instance",
                processor1, processor2);
    }
}
