package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code GraphComparator.applyDelta} method.
 */
public class GraphComparator_applyDelta_2_SDTest {

    @Test
    public void testApplyDelta() {
        // ----- Arrange -------------------------------------------------------
        // a simple source graph – a mutable list
        List<String> source = new ArrayList<>();
        source.add("alpha");

        // two mock Delta commands
        Delta delta1 = Mockito.mock(Delta.class);
        Delta delta2 = Mockito.mock(Delta.class);
        List<Delta> commands = Arrays.asList(delta1, delta2);

        // mock collaborators
        ID idFetcher = Mockito.mock(ID.class);
        DeltaProcessor processor = Mockito.mock(DeltaProcessor.class);

        // delta1 should be processed without incident
        Mockito.doNothing()
               .when(processor)
               .processDelta(Mockito.eq(source), Mockito.eq(delta1), Mockito.eq(idFetcher));

        // delta2 will throw an exception to simulate a processing failure
        RuntimeException simulatedFailure = new RuntimeException("simulated failure");
        Mockito.doThrow(simulatedFailure)
               .when(processor)
               .processDelta(Mockito.eq(source), Mockito.eq(delta2), Mockito.eq(idFetcher));

        // ----- Act -----------------------------------------------------------
        // invoke the method under test (no failFast flag supplied)
        List<DeltaError> errors = GraphComparator.applyDelta(source, commands, idFetcher, processor);

        // ----- Assert --------------------------------------------------------
        // exactly one error should be reported and it must correspond to delta2
        assertThat(errors, hasSize(1));
        DeltaError error = errors.get(0);
        assertThat(error.getDelta(), is(delta2));
        assertThat(error.getMessage(), containsString("simulated failure"));
    }
}
