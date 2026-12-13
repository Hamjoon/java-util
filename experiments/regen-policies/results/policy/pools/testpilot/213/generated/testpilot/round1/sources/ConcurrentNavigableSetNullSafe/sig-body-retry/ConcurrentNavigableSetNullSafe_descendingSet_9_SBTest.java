package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Arrays;
import java.util.NoSuchElementException;

public class ConcurrentNavigableSetNullSafe_descendingSet_9_SBTest {

    @Test
    public void testDescendingSet() {
        // Prepare an underlying concurrent navigable set with known ordering
        ConcurrentSkipListSet<Integer> underlying = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4, 5));
        // Wrap it with the null‑safe implementation (no custom comparator)
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(underlying, null);

        // Obtain the descending view
        NavigableSet<Integer> descending = safeSet.descendingSet();

        // Verify the view reports the correct first (largest) and last (smallest) elements
        assertEquals(Integer.valueOf(5), descending.first());
        assertEquals(Integer.valueOf(1), descending.last());

        // Verify iteration order is strictly descending
        Integer[] expectedOrder = {5, 4, 3, 2, 1};
        int idx = 0;
        for (Integer i : descending) {
            assertEquals(expectedOrder[idx++], i);
        }
        assertEquals("All elements should have been iterated", expectedOrder.length, idx);

        // Verify that modifications on the descending view affect the original set
        assertTrue(descending.remove(3));
        assertFalse(safeSet.contains(3));
        assertFalse(descending.contains(3));

        // Adding a new element through the descending view should be reflected in the original set
        descending.add(6);
        assertTrue(safeSet.contains(6));
        assertTrue(descending.contains(6));
        // The new element should appear at the beginning of the descending iteration
        assertEquals(Integer.valueOf(6), descending.first());

        // Null‑safety: attempting to add null should not modify the set and should return false
        boolean addedNull = descending.add(null);
        assertFalse("Adding null should return false", addedNull);
        assertFalse("Set must not contain null after add(null)", safeSet.contains(null));
        assertFalse("Descending view must not contain null after add(null)", descending.contains(null));

        // Ensure that calling first()/last() on an empty descending set throws NoSuchElementException
        // Clear the set via the original reference
        safeSet.clear();
        assertTrue(safeSet.isEmpty());
        assertTrue(descending.isEmpty());

        try {
            descending.first();
            fail("first() on empty set should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        try {
            descending.last();
            fail("last() on empty set should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
