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

        // Assert: modifications through the descending view affect the backing set
        assertTrue("Element 2 must be present before removal", backingSet.contains(2));
        descending.remove(2);
        assertFalse("Element 2 should have been removed via descending view", backingSet.contains(2));
        assertEquals("Backing set size should reflect removal", 2, backingSet.size());

        // Assert: the descending view reflects the removal as well
        assertFalse("Descending view should no longer contain removed element", descending.contains(2));
    }
}
