package com.cedarsoftware.util;

// Use GraphComparator and its nested types.
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.Delta.Command;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link GraphComparator#applyDelta(Object, List, ID, DeltaProcessor, boolean[])}.
 */
public class GraphComparator_applyDelta_2_STest {

    @Test
    public void testApplyDelta() {
        // ----- Arrange -------------------------------------------------------
        // a simple mutable source object – a map that will be "patched"
        Map<String, Object> source = new HashMap<>();
        source.put("original", "value");

        // mock a Delta – we only need the command; the rest of the fields are not used
        // by the implementation under test (they are only inspected by the DeltaProcessor).
        Delta delta = Mockito.mock(Delta.class);
        Mockito.when(delta.getCommand()).thenReturn(Command.SET); // any command works for this test

        // mock the ID fetcher – not used by our stubbed processor, but required by the API
        ID idFetcher = Mockito.mock(ID.class);

        // mock a DeltaProcessor – it will be called for each delta.
        // We make it return an empty error list, signalling success.
        DeltaProcessor processor = Mockito.mock(DeltaProcessor.class);
        Mockito.when(processor.processDelta(Mockito.same(source), Mockito.same(delta), Mockito.same(idFetcher)))
               .thenReturn(Collections.emptyList());

        // ----- Act -----------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                Collections.singletonList(delta),
                idFetcher,
                processor,
                false // failFast = false (default)
        );

        // ----- Assert ---------------------------------------------------------
        // No errors should be reported.
        assertThat(errors, is(empty()));

        // The processor must have been invoked exactly once with the supplied arguments.
        Mockito.verify(processor, Mockito.times(1))
               .processDelta(Mockito.same(source), Mockito.same(delta), Mockito.same(idFetcher));

        // The source map must remain unchanged because our stubbed processor does not mutate it.
        assertEquals("value", source.get("original"));
    }
}
