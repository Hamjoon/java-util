package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#removeAll(Collection)}.
 */
public class SealableNavigableSet_removeAll_30_STest {

    @Test
    public void testRemoveAll() {
        // Create a mutable set and populate it.
        // SealableNavigableSet does not have a no‑arg constructor; it wraps an existing NavigableSet.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<Integer>());
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // 1. Remove a collection that contains some existing elements.
        Collection<Integer> toRemove = Arrays.asList(2, 4, 6); // 6 is not present.
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("Set should contain three elements after removal", 3, set.size());
        assertFalse("Element 2 should have been removed", set.contains(2));
        assertFalse("Element 4 should have been removed", set.contains(4));
        assertTrue("Element 1 should still be present", set.contains(1));
        assertTrue("Element 3 should still be present", set.contains(3));
        assertTrue("Element 5 should still be present", set.contains(5));

        // 2. Remove a collection that does not affect the set.
        Collection<Integer> noEffect = Arrays.asList(10, 11);
        boolean unchanged = set.removeAll(noEffect);
        assertFalse("removeAll should report no change when nothing is removed", unchanged);
        assertEquals("Set size must remain unchanged", 3, set.size());

        // 3. Seal the set and verify that removeAll now throws IllegalStateException.
        set.seal();
        try {
            set.removeAll(Arrays.asList(1));
            fail("Expected IllegalStateException when calling removeAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
