package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@link GraphComparator#applyDelta(Object, List, ID, DeltaProcessor, boolean[])} method.
 */
public class GraphComparator_applyDelta_2_STest {

    @Test
    public void testApplyDelta() {
        // ----- Arrange -------------------------------------------------------
        // a simple source object – the actual content is irrelevant for this test
        Object source = new Object();

        // mock ID fetcher – not used by our stubbed processor, but required by the API
        @SuppressWarnings("unchecked")
        ID<Object> idFetcher = Mockito.mock(ID.class);
        Mockito.when(idFetcher.getId(Mockito.any())).thenReturn("dummy-id");

        // mock DeltaProcessor – we control its return value to simulate success / failure
        DeltaProcessor processor = Mockito.mock(DeltaProcessor.class);

        // create two mock Delta instances
        Delta deltaSuccess = Mockito.mock(Delta.class);
        Delta deltaFailure = Mockito.mock(Delta.class);

        // first delta will fail, second will succeed
        Mockito.when(processor.apply(source, deltaFailure, idFetcher)).thenReturn(false);
        Mockito.when(processor.apply(source, deltaSuccess, idFetcher)).thenReturn(true);

        // list of commands in the order they should be processed
        List<Delta> commands = Arrays.asList(deltaFailure, deltaSuccess);

        // ----- Act -----------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                commands,
                idFetcher,
                processor,
                false   // failFast = false (default behaviour)
        );

        // ----- Assert ---------------------------------------------------------
        // We expect exactly one error – the one corresponding to the failing delta
        assertThat("Exactly one error should be reported", errors, hasSize(1));

        DeltaError error = errors.get(0);
        // The error should reference the delta that failed
        assertThat("Error should reference the failing delta", error.getDelta(), is(deltaFailure));

        // Verify that the processor was invoked for both deltas (failFast = false)
        Mockito.verify(processor).apply(source, deltaFailure, idFetcher);
        Mockito.verify(processor).apply(source, deltaSuccess, idFetcher);
    }
}
