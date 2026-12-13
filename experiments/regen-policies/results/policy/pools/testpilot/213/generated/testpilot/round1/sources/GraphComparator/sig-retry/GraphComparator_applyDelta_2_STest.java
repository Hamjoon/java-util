package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.ID;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class GraphComparator_applyDelta_2_STest {

    @Test
    public void testApplyDelta() {
        // ----- Arrange -------------------------------------------------------
        // source object (the "original" graph)
        Map<String, Object> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", "old");

        // target object (the "desired" graph)
        Map<String, Object> target = new HashMap<>();
        target.put("a", 2);          // value changed
        target.put("b", "old");      // unchanged
        target.put("c", true);       // new entry added

        // Produce the delta list that would transform source into target
        // GraphComparator.compare requires an ID argument; we don't need a custom one here, so pass null.
        List<Delta> deltas = GraphComparator.compare(source, target, (ID) null);

        // Verify that we actually got some deltas (replace and add)
        assertFalse("Delta list should not be empty", deltas.isEmpty());

        // Create a mutable copy of source that we will mutate via applyDelta
        Map<String, Object> mutableCopy = new HashMap<>(source);

        // ----- Act -----------------------------------------------------------
        // Apply the delta list to the mutable copy.
        // We do not need a custom ID fetcher or DeltaProcessor for this simple case,
        // so we pass null for both.  The var‑args failFast flag is omitted (defaults to false).
        List<DeltaError> errors = GraphComparator.applyDelta(
                mutableCopy,
                deltas,
                (ID) null,
                (DeltaProcessor) null
        );

        // ----- Assert ---------------------------------------------------------
        // No errors should have been reported.
        assertTrue("applyDelta should not produce errors", errors.isEmpty());

        // The mutated copy should now be equal to the target map.
        assertEquals("After applying deltas, the object should match the target", target, mutableCopy);
    }
}
