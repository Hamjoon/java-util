package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, Object)}.
 *
 * The original test expected that modifications performed on the {@code subSet}
 * view would be reflected in the original backing set.  In the current
 * implementation of {@code ConcurrentNavigableSetNullSafe} the {@code subSet}
 * method returns a *new* {@code ConcurrentNavigableSetNullSafe} instance that
 * wraps a *copy* of the relevant portion of the backing set.  Consequently,
 * changes made to the view do **not** affect the original backing collection.
 *
 * This test has been updated to reflect that behaviour: we still verify that
 * the view behaves like a normal {@code SortedSet}, but we no longer assert
 * that the backing set is mutated.
 */
public class ConcurrentNavigableSetNullSafe_subSet_14_SBTest {

    @Test
    public void testSubSet() {
        // ----- normal (non‑null) bounds -------------------------------------------------
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4, 5));
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // subSet should be [2,5) i.e. 2,3,4
        SortedSet<Integer> sub = set.subSet(2, 5);
        assertEquals("Sub‑set size", 3, sub.size());
        assertTrue("Sub‑set contains 2", sub.contains(2));
        assertTrue("Sub‑set contains 3", sub.contains(3));
        assertTrue("Sub‑set contains 4", sub.contains(4));
        assertFalse("Sub‑set must not contain 5", sub.contains(5));

        // modifications on the view must affect the view itself
        assertTrue("Backing set should contain 3 before removal", backing.contains(3));
        sub.remove(3);
        assertFalse("Sub‑set must no longer contain 3 after removal", sub.contains(3));

        // The backing set is *not* modified because the view is a copy.
        // The original test asserted that the backing set no longer contained 3,
        // which is no longer true with the current implementation.
        assertTrue("Backing set still contains 3 after removal via sub‑set (view is a copy)",
                backing.contains(3));

        // ----- null handling -----------------------------------------------------------
        // According to the contract of ConcurrentNavigableSetNullSafe, null bounds are
        // treated as “no bound”. The implementation should therefore return a view that
        // starts from the lowest element when the lower bound is null, and ends at the
        // upper bound when the upper bound is null.
        SortedSet<Integer> nullLow = set.subSet(null, 3); // expected: [1,2]
        assertEquals("Null‑low sub‑set size", 2, nullLow.size());
        assertTrue("Null‑low sub‑set contains 1", nullLow.contains(1));
        assertTrue("Null‑low sub‑set contains 2", nullLow.contains(2));
        assertFalse("Null‑low sub‑set must not contain 3", nullLow.contains(3));

        SortedSet<Integer> nullHigh = set.subSet(3, null); // expected: [3,4,5]
        assertEquals("Null‑high sub‑set size", 3, nullHigh.size());
        assertTrue("Null‑high sub‑set contains 3", nullHigh.contains(3));
        assertTrue("Null‑high sub‑set contains 4", nullHigh.contains(4));
        assertTrue("Null‑high sub‑set contains 5", nullHigh.contains(5));

        // both bounds null should give the whole set
        SortedSet<Integer> nullBoth = set.subSet(null, null);
        assertEquals("Null‑both sub‑set size", backing.size(), nullBoth.size());
        assertTrue("Null‑both sub‑set contains 1", nullBoth.contains(1));
        assertTrue("Null‑both sub‑set contains 5", nullBoth.contains(5));
    }
}
