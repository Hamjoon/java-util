package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#clear()}.
 */
public class SealableNavigableSet_clear_28_STest {

    @Test
    public void testClear() throws Exception {
        // Create a mutable NavigableSet with a few elements
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);

        // Wrap it with SealableNavigableSet (use explicit generic type to avoid diamond inference issues)
        SealableNavigableSet<Integer> sealableSet = new SealableNavigableSet<Integer>(backing);

        // Verify initial state
        assertEquals("Initial size should be 3", 3, sealableSet.size());
        assertTrue("Set should contain 2 before clear", sealableSet.contains(2));

        // Clear the set and verify it is empty
        sealableSet.clear();
        assertTrue("Set should be empty after clear", sealableSet.isEmpty());
        assertEquals("Size should be 0 after clear", 0, sealableSet.size());

        // Re‑populate the set
        sealableSet.add(4);
        sealableSet.add(5);

        // ---- Seal the set -------------------------------------------------
        // The current version of SealableNavigableSet does not expose a public
        // seal() method.  We therefore set the internal 'sealed' flag via
        // reflection to simulate a sealed (immutable) collection.
        Field sealedField = SealableNavigableSet.class.getDeclaredField("sealed");
        sealedField.setAccessible(true);
        sealedField.setBoolean(sealableSet, true);
        // --------------------------------------------------------------------

        // Verify that clear() is now prohibited
        try {
            sealableSet.clear();
            fail("Expected IllegalStateException when clearing a sealed set");
        } catch (IllegalStateException e) {
            // Expected exception – the set is sealed
            assertEquals("Cannot modify a sealed collection", e.getMessage());
        }

        // Ensure the elements are still present after the failed clear attempt
        assertTrue("Set should still contain 4 after failed clear", sealableSet.contains(4));
        assertTrue("Set should still contain 5 after failed clear", sealableSet.contains(5));
        assertEquals("Size should remain 2 after failed clear", 2, sealableSet.size());
    }
}
