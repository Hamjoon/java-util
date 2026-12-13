package com.cedarsoftware.util;

import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class SealableNavigableSet_removeAll_30_STest {

    @Test
    public void testRemoveAll() {
        // -----------------------------------------------------------------
        // 1. Normal (un‑sealed) behavior
        // -----------------------------------------------------------------
        // SealableNavigableSet does not provide a no‑arg constructor; it requires a
        // Comparator for the underlying NavigableSet.  Using the natural order
        // comparator gives us a regular sorted set behaviour.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(Comparator.naturalOrder());

        // populate the set
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // collection to remove – contains some present elements (2,4) and one absent (99)
        Collection<Integer> toRemove = Arrays.asList(2, 4, 99);

        // removeAll should return true because at least one element is removed
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);

        // after removal the set must contain only the elements that were not removed
        List<Integer> expected = Arrays.asList(1, 3, 5);
        assertEquals("Set contents after removeAll are incorrect",
                new HashSet<>(expected), new HashSet<>(set));

        // calling removeAll with a collection that matches no elements should return false
        boolean unchanged = set.removeAll(Collections.singleton(99));
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        assertEquals("Set must stay unchanged when nothing is removed",
                new HashSet<>(expected), new HashSet<>(set));

        // -----------------------------------------------------------------
        // 2. Sealed behavior – modifications must be prohibited
        // -----------------------------------------------------------------
        // The Sealable interface defines the seal() operation.  The concrete
        // SealableNavigableSet implements this interface, but the method is not
        // declared directly on the class, so we invoke it via the interface.
        ((Sealable) set).seal(); // make the set immutable

        // Attempting to remove elements from a sealed set should throw IllegalStateException
        try {
            set.removeAll(Arrays.asList(1, 3));
            fail("Expected IllegalStateException when calling removeAll on a sealed set");
        } catch (IllegalStateException e) {
            // expected path
        }

        // Verify that the set content is still the same after the failed operation
        assertEquals("Sealed set must remain unchanged after failed removeAll",
                new HashSet<>(expected), new HashSet<>(set));
    }
}
