package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;

/**
 * Tests for {@link SealableSet#remove(Object)}.
 */
public class SealableSet_remove_11_SBTest {

    @Test
    public void testRemove() {
        // Create a SealableSet backed by a mutable HashSet
        SealableSet<String> set = new SealableSet<String>(new HashSet<String>());

        // Populate the set
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));

        // Removing an existing element should return true and actually remove it
        assertTrue(set.remove("alpha"));
        assertFalse(set.contains("alpha"));

        // Removing a non‑existent element should return false
        assertFalse(set.remove("gamma"));

        // Add another element, seal the set and verify that remove now throws
        assertTrue(set.add("delta"));
        SealableSet<String> sealed = set.seal(); // obtain a sealed view

        try {
            sealed.remove("delta");
            fail("Expected IllegalStateException when removing from a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – the set is sealed
        }
    }
}
