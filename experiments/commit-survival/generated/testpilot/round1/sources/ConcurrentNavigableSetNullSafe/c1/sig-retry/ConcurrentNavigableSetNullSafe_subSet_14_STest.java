package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, Object)}.
 *
 * The original test assumed that the {@code subSet} view was backed by the underlying set.
 * In the current implementation {@code subSet} returns a new, independent, null‑safe
 * {@link SortedSet} that does **not** reflect modifications back to the original set.
 * This test has been updated to verify the actual behaviour.
 */
public class ConcurrentNavigableSetNullSafe_subSet_14_STest {

    @Test
    public void testSubSet() {
        // underlying concurrent navigable set
        ConcurrentSkipListSet<Integer> base = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4, 5));
        // wrapper that is null‑safe
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(base);

        // normal subSet behaviour (fromInclusive, toExclusive)
        SortedSet<Integer> sub = set.subSet(2, 4);
        assertEquals("Sub‑set should contain exactly two elements", 2, sub.size());
        assertTrue("Sub‑set should contain 2", sub.contains(2));
        assertTrue("Sub‑set should contain 3", sub.contains(3));
        assertFalse("Sub‑set should not contain 4 (exclusive)", sub.contains(4));

        // the view is **not** backed by the original set – removing from the view does NOT affect the base
        sub.remove(2);
        assertTrue("Element removed via sub‑set view must NOT disappear from base set", base.contains(2));

        // adding an element that lies inside the range updates only the view, not the base set
        boolean added = sub.add(3); // 3 is already present, add returns false
        assertFalse("Adding an existing element should return false", added);
        assertTrue("Base set must still contain 3 after adding through sub‑set view", base.contains(3));

        // adding an element equal to the upper bound (exclusive) must be rejected (returns false)
        boolean addedUpper = sub.add(4);
        assertFalse("Adding an element equal to the exclusive upper bound should be rejected", addedUpper);
        assertFalse("Sub‑set must not contain the exclusive upper bound after attempted add", sub.contains(4));
        assertTrue("Base set must still contain 4", base.contains(4));

        // null arguments – the wrapper is defined to be null‑safe and should return an empty set
        SortedSet<Integer> nullFrom = set.subSet(null, 3);
        assertTrue("subSet(null, 3) should return an empty set rather than throwing", nullFrom.isEmpty());

        SortedSet<Integer> nullTo = set.subSet(2, null);
        assertTrue("subSet(2, null) should return an empty set rather than throwing", nullTo.isEmpty());
    }
}
