package com.cedarsoftware.util;

// com.cedarsoftware.util.ConcurrentNavigableSetNullSafe
// public NavigableSet<E> tailSet(E fromElement, boolean inclusive)

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_tailSet_13_STest {

    @Test
    public void testTailSet() {
        // ----- set up a base concurrent navigable set -----
        ConcurrentSkipListSet<Integer> base = new ConcurrentSkipListSet<>();
        base.add(1);
        base.add(2);
        base.add(3);
        base.add(4);
        base.add(5);

        // ----- wrap it with the null‑safe implementation -----
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(base);

        // ----- basic tailSet behaviour (inclusive = true) -----
        NavigableSet<Integer> tailInclusive = safeSet.tailSet(3, true);
        assertThat(tailInclusive, Matchers.containsInAnyOrder(3, 4, 5));
        assertEquals(3, tailInclusive.size());

        // ----- basic tailSet behaviour (inclusive = false) -----
        NavigableSet<Integer> tailExclusive = safeSet.tailSet(3, false);
        assertThat(tailExclusive, Matchers.containsInAnyOrder(4, 5));
        assertEquals(2, tailExclusive.size());

        // ----- verify that the view reflects changes made through the safe wrapper -----
        safeSet.remove(4);
        assertFalse(safeSet.contains(4));
        assertFalse(tailInclusive.contains(4));
        assertFalse(tailExclusive.contains(4));

        // ----- add a null element via the null‑safe wrapper -----
        safeSet.add(null);
        safeSet.add(0);   // element that is less than any positive integer

        // ----- tailSet from null (inclusive) should contain the whole set, including null -----
        NavigableSet<Integer> tailFromNull = safeSet.tailSet(null, true);
        // Expected elements: null, 0, 1, 2, 3, 5 (4 was removed above)
        assertThat(tailFromNull, Matchers.containsInAnyOrder((Integer) null, 0, 1, 2, 3, 5));
        assertEquals(6, tailFromNull.size());

        // ----- tailSet from null (exclusive) should contain everything except null -----
        NavigableSet<Integer> tailFromNullExcl = safeSet.tailSet(null, false);
        assertThat(tailFromNullExcl, Matchers.containsInAnyOrder(0, 1, 2, 3, 5));
        assertEquals(5, tailFromNullExcl.size());
        assertFalse(tailFromNullExcl.contains(null));
    }
}
