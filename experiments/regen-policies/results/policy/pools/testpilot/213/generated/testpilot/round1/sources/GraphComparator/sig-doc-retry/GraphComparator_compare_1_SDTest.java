package com.cedarsoftware.util;

// Use this package and copy the imports your test needs.
import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link GraphComparator#compare(Object, Object, ID)}.
 */
public class GraphComparator_compare_1_SDTest {

    @Test
    public void testCompare() {
        // ID fetcher that simply returns the object itself as its identifier.
        ID idFetcher = new ID() {
            @Override
            public Object getId(Object o) {
                return o;
            }
        };

        // -----------------------------------------------------------------
        // 1. Identical objects – the comparator should report no deltas.
        // -----------------------------------------------------------------
        List<Delta> identical = GraphComparator.compare("node", "node", idFetcher);
        assertTrue("No differences should be reported for identical objects", identical.isEmpty());

        // -----------------------------------------------------------------
        // 2. Different objects – the comparator should report a single delta.
        // -----------------------------------------------------------------
        List<Delta> different = GraphComparator.compare("source", "target", idFetcher);
        assertThat("A single difference should be reported", different, Matchers.hasSize(1));

        Delta delta = different.get(0);

        // The command must be a valid enum constant (ADD, REMOVE, REPLACE, etc.).
        // GraphComparator.Delta is a record, so the accessor is `command()` (not `getCommand()`).
        assertNotNull("Delta command must not be null", delta.command());

        // The identifier reported by the delta should be the identifier of the source object.
        assertEquals("The delta identifier should match the source object's id", "source", delta.getId());
    }
}
