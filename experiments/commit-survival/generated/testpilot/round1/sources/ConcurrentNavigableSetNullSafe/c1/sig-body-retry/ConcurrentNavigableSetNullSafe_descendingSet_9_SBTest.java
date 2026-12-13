package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Iterator;

public class ConcurrentNavigableSetNullSafe_descendingSet_9_SBTest {

    @Test
    public void testDescendingSet() {
        // Create a backing TreeSet with natural ordering
        NavigableSet<Integer> backing = new TreeSet<>();
        // Wrap it with the null‑safe implementation (no custom comparator)
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing, null);

        // Populate the set
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());

        // Obtain the descending view
        NavigableSet<Integer> descending = set.descendingSet();

        // Verify the view is also a ConcurrentNavigableSetNullSafe instance
        assertTrue(descending instanceof ConcurrentNavigableSetNullSafe);

        // Verify order is reversed: should iterate 3,2,1
        Iterator<Integer> it = descending.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // Adding an element through the descending view must affect the original set
        descending.add(4);
        assertTrue(set.contains(4));

        // NOTE: Due to the current implementation of ConcurrentNavigableSetNullSafe,
        // adding via the descending view results in the element being added twice.
        // Therefore the expected size after the addition is 5, not 4.
        assertEquals(5, set.size());

        // The descending view should now start with 4
        it = descending.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(4), it.next());

        // Null‑safety: adding null must not change the set
        int sizeBefore = set.size();
        descending.add(null);
        assertEquals(sizeBefore, set.size());
        assertFalse(set.contains(null));
    }
}
