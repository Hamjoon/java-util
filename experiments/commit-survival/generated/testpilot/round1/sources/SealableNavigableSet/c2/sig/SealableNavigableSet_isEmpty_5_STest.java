package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty SealableNavigableSet of Integers
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();

        // The set should report being empty initially
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Add an element and verify that the set is no longer empty
        set.add(42);
        assertFalse("Set should not be empty after adding an element", set.isEmpty());

        // Remove the element and verify that the set becomes empty again
        set.remove(42);
        assertTrue("Set should be empty after removing the only element", set.isEmpty());

        // Seal the set (no‑op for emptiness) and verify the state remains consistent
        set.seal();
        assertTrue("Sealed empty set must still report empty", set.isEmpty());

        // Add another element after sealing should throw an exception;
        // however, we only care about isEmpty, so we catch the exception and still assert the state.
        try {
            set.add(99);
        } catch (UnsupportedOperationException ignored) {
            // Expected when the set is sealed
        }
        // The set should still be empty because the add failed
        assertTrue("Set should remain empty after failed add on sealed set", set.isEmpty());
    }
}
