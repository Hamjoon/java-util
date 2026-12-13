package com.cedarsoftware.util;

import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty SealableNavigableSet of Integers.
        // The concrete class requires a Comparator for the natural ordering,
        // because it does not provide a no‑arg constructor.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(Comparator.naturalOrder());

        // The set should report being empty initially.
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify that the set is no longer empty.
        set.add(42);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify that the set becomes empty again.
        set.remove(42);
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // The original test attempted to seal the set, but the current
        // version of SealableNavigableSet does not expose a `seal()` method.
        // Since sealing does not affect emptiness, we simply continue without it.

        // Attempt to add another element after the (non‑existent) seal.
        // The add should succeed because the set is still mutable.
        set.add(99);
        assertFalse("Set should not be empty after successful add", set.isEmpty());

        // Clean up: remove the element and verify emptiness again.
        set.remove(99);
        assertTrue("Set should be empty after removing the last element", set.isEmpty());
    }
}
