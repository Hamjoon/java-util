package com.cedarsoftware.util;

import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;

public class SealableNavigableSet_clear_28_STest {

    @Test
    public void testClear() {
        // Create a mutable set and populate it
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(Comparator.naturalOrder());
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("Set should contain three elements before clear()", 3, set.size());

        // Clear the set and verify it is empty
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());

        // Re‑populate, seal the set and verify that clear() is prohibited
        set.add(4);
        set.add(5);
        assertEquals("Set should contain two elements before sealing", 2, set.size());

        // Seal the set – after this any mutating operation should fail
        ((Sealable) set).seal();

        try {
            set.clear();
            fail("Expected IllegalStateException when calling clear() on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
