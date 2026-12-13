package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Tests the {@code CompactSet.builder()} fluent API.
 */
public class CompactSet_builder_17_SBUTest {

    @Test
    public void testBuilder() {
        // ---- Test a case‑insensitive, sorted CompactSet ----
        CompactSet<String> sorted = CompactSet.<String>builder()
                .caseSensitive(false)   // ignore case
                .sortedOrder()          // natural ordering
                .compactSize(70)        // custom threshold (no observable effect here)
                .build();

        // Verify the set is created
        assertNotNull("Builder should produce a non‑null set", sorted);
        // Add elements with mixed case
        sorted.add("b");
        sorted.add("A");
        sorted.add("c");

        // Size should be 3 (case‑insensitive, so "A" and "a" would be the same entry)
        assertEquals("Sorted set should contain three distinct elements", 3, sorted.size());

        // Both lower‑case and upper‑case look‑ups must succeed
        assertTrue("Set should contain \"a\" (case‑insensitive)", sorted.contains("a"));
        assertTrue("Set should contain \"A\" (case‑insensitive)", sorted.contains("A"));

        // Iteration order must be natural (alphabetical) but the stored value
        // retains the case of the first inserted element.  Since "A" was inserted,
        // it appears as "A" in the iteration.
        Iterator<String> itSorted = sorted.iterator();
        assertEquals("First element should be \"A\" (original case of first inserted element)", "A", itSorted.next());
        assertEquals("Second element should be \"b\"", "b", itSorted.next());
        assertEquals("Third element should be \"c\"", "c", itSorted.next());
        assertFalse("No more elements expected", itSorted.hasNext());

        // ---- Test an insertion‑ordered CompactSet ----
        CompactSet<String> ordered = CompactSet.<String>builder()
                .insertionOrder()   // preserve insertion order
                .build();

        assertNotNull("Builder should produce a non‑null set for insertion order", ordered);
        ordered.add("first");
        ordered.add("second");
        ordered.add("third");

        // Verify iteration follows insertion order
        Iterator<String> itOrdered = ordered.iterator();
        assertEquals("First inserted element should be first", "first", itOrdered.next());
        assertEquals("Second inserted element should be second", "second", itOrdered.next());
        assertEquals("Third inserted element should be third", "third", itOrdered.next());
        assertFalse("No more elements expected in ordered set", itOrdered.hasNext());

        // Ensure two separate builder calls produce independent instances
        CompactSet<String> another = CompactSet.<String>builder().build();
        assertNotSame("Each builder call must return a distinct set instance", ordered, another);
    }
}
