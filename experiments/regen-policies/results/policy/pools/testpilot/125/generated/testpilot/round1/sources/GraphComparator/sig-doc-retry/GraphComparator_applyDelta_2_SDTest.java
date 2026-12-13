package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.GraphComparator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests the {@code GraphComparator.applyDelta} method.
 */
public class GraphComparator_applyDelta_2_SDTest {

    @Test
    public void testApplyDelta() {
        // ----- arrange -------------------------------------------------------
        // a dummy source object – the actual content is irrelevant for this test
        Object source = new Object();

        // a mocked Delta instance – we only need to verify that it is handed to the processor
        GraphComparator.Delta delta = Mockito.mock(GraphComparator.Delta.class);
        List<GraphComparator.Delta> commands = Collections.singletonList(delta);

        // a mocked ID fetcher – not used by the processor in this simple scenario
        GraphComparator.ID idFetcher = Mockito.mock(GraphComparator.ID.class);

        // a mocked DeltaProcessor – we will verify that its processDelta method is invoked
        GraphComparator.DeltaProcessor processor = Mockito.mock(GraphComparator.DeltaProcessor.class);

        // ----- act -----------------------------------------------------------
        // invoke the method under test; failFast is set to false (the var‑args form)
        List<GraphComparator.DeltaError> errors = GraphComparator.applyDelta(
                source,
                commands,
                idFetcher,
                processor,
                false
        );

        // ----- assert ---------------------------------------------------------
        // No errors should be reported
        assertThat(errors, is(empty()));

        // The processor must have been called exactly once with our mocked delta and idFetcher
        Mockito.verify(processor, Mockito.times(1)).processDelta(delta, idFetcher);
    }
}
