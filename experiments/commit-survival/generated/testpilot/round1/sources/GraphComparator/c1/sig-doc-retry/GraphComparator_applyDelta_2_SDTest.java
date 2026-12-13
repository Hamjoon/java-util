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

        // mock collaborator for ID lookup
        ID idFetcher = Mockito.mock(ID.class);

        // custom DeltaProcessor implementation that mimics the desired behaviour:
        //   * delta1 – processed without incident
        //   * delta2 – throws a RuntimeException to simulate a failure
        DeltaProcessor processor = new DeltaProcessor() {
            @Override
            public void processDelta(Object src, Delta delta, ID id) {
                if (delta == delta2) {
                    throw new RuntimeException("simulated failure");
                }
                // delta1 (and any other delta) is a no‑op
            }
        };

        // ----- Act -----------------------------------------------------------
        // invoke the method under test (no failFast flag supplied)
        List<DeltaError> errors = GraphComparator.applyDelta(source, commands, idFetcher, processor);

        // ----- Assert --------------------------------------------------------
        // exactly one error should be reported and it must correspond to delta2
        assertThat(errors, hasSize(1));
        DeltaError error = errors.get(0);
        // DeltaError exposes its data via public fields (delta, message)
        assertThat(error.delta, is(delta2));
        assertThat(error.message, containsString("simulated failure"));
    }
}
