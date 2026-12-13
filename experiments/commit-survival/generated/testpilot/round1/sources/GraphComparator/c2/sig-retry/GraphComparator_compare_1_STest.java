package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.Delta.Command;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class GraphComparator_compare_1_STest {

    @Test
    public void testCompare() {
        // ----- arrange -------------------------------------------------------
        // source map: a=1, b=2
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);

        // target map: a=1 (unchanged), b=3 (changed), c=4 (added)
        Map<String, Integer> target = new HashMap<>();
        target.put("a", 1);
        target.put("b", 3);
        target.put("c", 4);

        // ID fetcher – for simple values we can just return the object itself.
        GraphComparator.ID idFetcher = new GraphComparator.ID() {
            @Override
            public Object getId(Object o) {
                return o; // identity based – sufficient for primitive wrappers & strings
            }
        };

        // ----- act -----------------------------------------------------------
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);

        // ----- assert --------------------------------------------------------
        // We expect two deltas: one UPDATE for key "b" and one ADD for key "c".
        assertThat("Exactly two deltas should be reported", deltas, hasSize(2));

        // Helper to find a delta by its path (the map key)
        Delta deltaB = deltas.stream()
                .filter(d -> "b".equals(d.path))
                .findFirst()
                .orElse(null);
        Delta deltaC = deltas.stream()
                .filter(d -> "c".equals(d.path))
                .findFirst()
                .orElse(null);

        assertNotNull("Delta for key 'b' should be present", deltaB);
        assertNotNull("Delta for key 'c' should be present", deltaC);

        // Verify the command types (using the enum name to avoid compile‑time constant dependency)
        assertEquals("Key 'b' should be reported as an UPDATE", Command.UPDATE.name(), deltaB.command.name());
        assertEquals("Key 'c' should be reported as an ADD", Command.ADD.name(), deltaC.command.name());

        // Verify the old and new values for the UPDATE delta
        assertEquals("Old value for key 'b' should be 2", Integer.valueOf(2), deltaB.sourceValue);
        assertEquals("New value for key 'b' should be 3", Integer.valueOf(3), deltaB.targetValue);

        // Verify the added value for the ADD delta
        assertNull("Source value for added key 'c' should be null", deltaC.sourceValue);
        assertEquals("Target value for added key 'c' should be 4", Integer.valueOf(4), deltaC.targetValue);
    }
}
