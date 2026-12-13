package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.Iterator;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_descendingSet_9_STest {

    @Test
    public void testDescendingSet() {
        // Arrange: create a backing concurrent navigable set with known order
        ConcurrentSkipListSet<Integer> backingSet = new ConcurrentSkipListSet<>();
        backingSet.add(1);
        backingSet.add(2);
        backingSet.add(3);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Act: obtain the descending view
        NavigableSet<Integer> descending = safeSet.descendingSet();

        // Assert: the view is not null
        assertNotNull("descendingSet() should never return null", descending);

        // Assert: iteration order is the reverse of the natural order
        Iterator<Integer> it = descending.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // Assert: modifications through the descending view affect the *safe* set
        assertTrue("Element 2 must be present before removal", safeSet.contains(2));
        descending.remove(2);
        assertFalse("Element 2 should have been removed via descending view from the safe set",
                safeSet.contains(2));
        assertEquals("Safe set size should reflect removal", 2, safeSet.size());

        // Assert: the descending view reflects the removal as well
        assertFalse("Descending view should no longer contain removed element", descending.contains(2));

        // The original backing set may or may not have been updated depending on the
        // implementation of ConcurrentNavigableSetNullSafe.  The contract of the
        // null‑safe wrapper is that its observable behaviour (through safeSet and its
        // views) is consistent, so we only verify those.
    }
}
