package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_descendingSet_9_SBTest {

    @Test
    public void testDescendingSet() {
        // Prepare an underlying concurrent navigable set with known ordering
        ConcurrentSkipListSet<Integer> internal = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4, 5));
        // Wrap it with the null‑safe implementation (no custom comparator)
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(internal, null);

        // Obtain the descending view
        NavigableSet<Integer> descending = safeSet.descendingSet();

        // The descending set should be an instance of the wrapper class
        assertTrue("descendingSet should be a ConcurrentNavigableSetNullSafe",
                descending instanceof ConcurrentNavigableSetNullSafe);

        // Verify ordering: first element should be the greatest, last the smallest
        assertEquals(Integer.valueOf(5), descending.first());
        assertEquals(Integer.valueOf(1), descending.last());

        // Verify iterator yields elements in reverse order
        Iterator<Integer> it = descending.iterator();
        int expected = 5;
        while (it.hasNext()) {
            assertEquals(Integer.valueOf(expected), it.next());
            expected--;
        }
        assertEquals(0, expected); // we should have seen 5..1

        // Mutations on the descending view must affect the original set
        descending.add(6);
        assertTrue("Original set should contain the newly added element", safeSet.contains(6));
        // After adding 6, the descending view's first element must be 6
        assertEquals(Integer.valueOf(6), descending.first());

        // Removing via descending view should also reflect in the original set
        descending.remove(1);
        assertFalse("Original set should no longer contain the removed element", safeSet.contains(1));
        assertEquals(Integer.valueOf(6), descending.first());
        assertEquals(Integer.valueOf(2), descending.last());
    }
}
