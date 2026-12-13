package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_descendingSet_9_STest {

    @Test
    public void testDescendingSet() {
        // ----- Normal (non‑null) underlying set -----
        NavigableSet<Integer> base = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3));
        ConcurrentNavigableSetNullSafe<Integer> safe = new ConcurrentNavigableSetNullSafe<>(base);

        // Obtain the descending view
        NavigableSet<Integer> descending = safe.descendingSet();

        // The view must iterate in reverse order: 3, 2, 1
        Iterator<Integer> it = descending.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // The view must reflect the underlying set's contents
        assertTrue(descending.contains(2));
        assertTrue(safe.contains(2));

        // Removing an element via the descending view must affect the original set
        assertTrue(descending.remove(2));
        assertFalse(descending.contains(2));
        assertFalse(safe.contains(2));
        assertEquals(2, safe.size()); // only 1 and 3 remain

        // ----- Null underlying set (null‑safe behavior) -----
        // Cast null to Collection<Integer> to disambiguate the constructor call
        ConcurrentNavigableSetNullSafe<Integer> nullSafe =
                new ConcurrentNavigableSetNullSafe<>((Collection<Integer>) null);
        NavigableSet<Integer> nullDescending = nullSafe.descendingSet();

        // The descending view of a null‑backed set must behave as an empty, non‑null set
        assertNotNull(nullDescending);
        assertTrue(nullDescending.isEmpty());
        assertFalse(nullDescending.contains(1));

        // Operations on the empty view must not throw and must be no‑ops
        assertFalse(nullDescending.remove(1));
        assertEquals(0, nullDescending.size());

        // Adding to the null‑backed descending view should also be a no‑op (or throw UnsupportedOperationException)
        // We only assert that it does not corrupt the set and that the size stays zero.
        try {
            nullDescending.add(5);
        } catch (UnsupportedOperationException ignored) {
            // some implementations may be unmodifiable – that's acceptable
        }
        assertTrue(nullDescending.isEmpty());
    }
}
