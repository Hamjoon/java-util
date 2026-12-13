package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests the {@code iterator()} implementation of {@link ConcurrentNavigableSetNullSafe}.
 * The iterator must correctly un‑mask a stored {@code null} value and support the
 * {@code remove()} operation.
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_SBTest {

    @Test
    public void testIterator() {
        // Create a null‑safe navigable set backed by a ConcurrentSkipListSet.
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a null element and two regular strings.
        assertTrue("null should be added", set.add(null));
        assertTrue("\"a\" should be added", set.add("a"));
        assertTrue("\"b\" should be added", set.add("b"));

        // Verify iterator returns all three elements (order is natural; null is considered the smallest).
        Iterator<String> it = set.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals("Iterator should return three elements", 3, collected.size());
        assertTrue("Result must contain null", collected.contains(null));
        assertTrue("Result must contain \"a\"", collected.contains("a"));
        assertTrue("Result must contain \"b\"", collected.contains("b"));

        // -----------------------------------------------------------------
        // Verify that the iterator's remove() correctly removes the element
        // that was just returned, regardless of whether it is null or a regular value.
        // -----------------------------------------------------------------
        set.clear();
        assertTrue(set.add("x"));
        assertTrue(set.add(null));

        Iterator<String> it2 = set.iterator();
        // Retrieve the first element (could be null or \"x\" depending on implementation ordering).
        String first = it2.next();
        // Remove the element that was just returned.
        it2.remove();

        // After removal the set must no longer contain the element that was removed.
        assertFalse("Set must no longer contain the removed element", set.contains(first));

        // Determine the element that should still be present.
        String remaining = (first == null) ? "x" : null;
        assertTrue("Set must still contain the remaining element", set.contains(remaining));

        // The set size must be exactly 1 after the removal.
        assertEquals("Set size must be 1 after removal", 1, set.size());
    }
}
