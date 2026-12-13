package com.cedarsoftware.util;

// Use GraphComparator and its nested types.
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;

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
 * Tests for {@link GraphComparator#applyDelta(Object, List, ID, DeltaProcessor, boolean)}.
 *
 * This test avoids the need to construct a concrete {@link com.cedarsoftware.util.GraphComparator.Delta}
 * instance by passing an empty delta list. It verifies that:
 * <ul>
 *   <li>No errors are reported.</li>
 *   <li>The supplied {@link DeltaProcessor} is not invoked.</li>
 *   <li>The source object remains unchanged.</li>
 * </ul>
 */
public class GraphComparator_applyDelta_2_STest {

    @Test
    public void testApplyDeltaWithNoDeltas() {
        // ----- Arrange -------------------------------------------------------
        // a simple mutable source object – a map that will be "patched"
        Map<String, Object> source = new HashMap<>();
        source.put("original", "value");

        // mock the ID fetcher – not used because there are no deltas
        ID idFetcher = Mockito.mock(ID.class);

        // mock a DeltaProcessor – it should never be called
        DeltaProcessor processor = Mockito.mock(DeltaProcessor.class);

        // ----- Act -----------------------------------------------------------
        List<DeltaError> errors = GraphComparator.applyDelta(
                source,
                Collections.emptyList(), // no deltas
                idFetcher,
                processor,
                false // failFast = false (default)
        );

        // ----- Assert ---------------------------------------------------------
        // No errors should be reported.
        assertThat(errors, is(empty()));

        // The processor must not have been invoked.
        Mockito.verifyNoInteractions(processor);

        // The source map must remain unchanged.
        assertEquals("value", source.get("original"));
    }
}
